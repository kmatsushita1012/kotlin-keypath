# id付きKeyPath生成仕様（KSP実装向け）

## 1. 目的

- Arrow Optics の `Lens` に依存せず、`setter` と `key` を1つの型で兼用する。
- 同型プロパティ（例: `List<X>` が複数）でも衝突しない、安定したIDを提供する。
- この仕様を別リポジトリの KSP ライブラリ実装の正本とする。

## 2. 成果物（生成されるクラス）

### 2.1 コア型

```kotlin
interface KeyPath<S, T> {
    val id: String
    fun get(source: S): T
    fun set(source: S, value: T): S

    fun modify(source: S, transform: (T) -> T): S = set(source, transform(get(source)))
}
```

- `id` はKeyPathの一意識別子として使う。
- `set` が `Lens.set` 相当
- `get` はデバッグ・テスト・将来の `combine` 補助で利用可能。

### 2.2 実装型（生成物内部で使用）

```kotlin
data class GeneratedKeyPath<S, T>(
    override val id: String,
    private val getter: (S) -> T,
    private val setter: (S, T) -> S
) : KeyPath<S, T> {
    override fun get(source: S): T = getter(source)
    override fun set(source: S, value: T): S = setter(source, value)
}
```

## 3. アノテーションと生成ルール

### 3.1 アノテーション

- `@KeyPathable` を `data class State` に付与する。

```kotlin
@KeyPathable
data class State(
    val festivals: List<Festival> = emptyList(),
    val selectedFestival: Festival? = null,
    val districts: List<District> = emptyList()
)
```

### 3.2 生成先

- 生成先は、`@KeyPathable` を付与した data class の `companion object`。
- 各プロパティに対して、**同名の静的プロパティ**を生成する。
- 例: `State.festivals`, `State.selectedFestival`, `State.districts`

### 3.3 生成内容

```kotlin
@KeyPathable
data class State(
    val festivals: List<Festival> = emptyList(),
    val selectedFestival: Festival? = null,
    val districts: List<District> = emptyList()
) {
    companion object
}

// generated
val State.Companion.festivals: KeyPath<State, List<Festival>>
    get() = GeneratedKeyPath(
        id = "com.studiomk...OnboardingPresenter.State.festivals",
        getter = { it.festivals },
        setter = { s, v -> s.copy(festivals = v) }
    )

val State.Companion.selectedFestival: KeyPath<State, Festival?>
    get() = ...

val State.Companion.districts: KeyPath<State, List<District>>
    get() = ...
```

- `val` ごとに `KeyPath` を1つ生成する。
- `set` は必ず `copy(...)` で生成する。
- `var` は対象外（State は `val` 前提）。

## 4. id 仕様（最重要）

- **形式**: `"<fully-qualified-class-name>.<property-name>"`
- 例: `com.studiomk.matool....OnboardingPresenter.State.districts`
- 要件:
  - 文字列はビルドごとに決定的であること
  - 同一プロジェクト内で一意であること
  - 同型プロパティでも衝突しないこと

## 5. スコープ/非スコープ

### スコープ

- 1階層プロパティの `KeyPath` 生成
- `id/get/set/modify` を持つ最低限 API
- `copy` ベース setter 生成

### 非スコープ（初版ではやらない）

- ネスト合成（`a.b.c`）の自動生成
- `List` 要素 path (`items[index]`) 生成
- 差分パッチ生成

## 6. エラー方針（KSP）

- `data class` 以外への `@KeyPathable` は compile error
- `copy` 不可能なケースは compile error
- private プロパティは生成対象外（warning）

## 7. 利用イメージ

```kotlin
@KeyPathable
data class State(
    val festivals: List<Festival> = emptyList(),
    val districts: List<District> = emptyList()
) {
    companion object
}

val festivalPath: KeyPath<State, List<Festival>> = State.festivals
val nextState = State.festivals.set(currentState, listOf(...))
```


## 8. テスト観点（KSPライブラリ側）

- 生成された `id` が期待文字列と一致する
- `set` が `copy` と同値動作をする
- null許容・ジェネリクス・nested class で生成が壊れない
- 同型プロパティ複数でも `id` が衝突しない
