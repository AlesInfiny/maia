---
title: Java 編 （CSR 編）
description: CSR アプリケーションの サーバーサイドで動作する Java アプリケーションの 開発手順を解説します。
---

# E2E テストのバックエンド設定 {#top}

E2E テストの利用により、フロントエンド・バックエンドアプリケーションからデータベースまで一気通貫での動作確認を効率的に行うことができます。
E2E テストの実行ツールとして [Playwright :material-open-in-new:](https://playwright.dev/){ target=_blank } を使用します。

本ページでは、 E2E テストを実行する際のバックエンドアプリ関連の設定について説明します。
Playwright のインストール方法等については、 [E2E テストの設定](../vue-js/e2e-test-settings.md) を参照してください。

## テスト実行時のバックエンドアプリの起動 {#start-backend-on-test}

Playwright は、 `playwright.config.ts` の `webServer` に指定したコマンドで、テストの実行前にバックエンドアプリを起動します。
`playwright.config.ts` の全体とフロントエンドアプリの起動については、 [テスト実行時の設定](../vue-js/e2e-test-settings.md#test-config-settings) を参照してください。

サンプルアプリケーション Dressca の Consumer アプリでは、バックエンドアプリの起動を以下のように設定します。

```typescript title="playwright.config.ts"
--8<-- "samples/web-csr/dressca-frontend/consumer/playwright.config.ts:43:51"
```

- `command`: Gradle の `bootRunDev` タスクで、バックエンドアプリを起動します。
- `cwd`: Gradle ラッパーを配置したバックエンドアプリのルートフォルダーを指定します。
- `url`: 起動の完了を確認する URL を指定します。 Playwright は、この URL から正常なレスポンスが返るまでテストを開始しません。
- `reuseExistingServer`: CI 環境以外では、すでに起動しているバックエンドアプリがあれば、新たに起動せずにそれを使用します。
- `timeout`: 起動の完了を待つ時間の上限を指定します。

`bootRunDev` タスクは、 `local` プロファイルを指定してアプリケーションを起動するタスクです。
web-consumer プロジェクトの `build.gradle` に、以下のように定義します。

```groovy title="web-consumer/build.gradle"
--8<-- "samples/web-csr/dressca-backend/web-consumer/build.gradle:52:58"
```

`command` で実行する Gradle ラッパーは、 OS に応じて切り替えます。
Windows のコマンドプロンプトは `./gradlew` という記法を解決できず、 Linux や macOS では `gradlew` だけでは `PATH` から見つからないためです。
`process.platform` で OS を判定し、 Windows では `gradlew.bat` を、それ以外の OS では `./gradlew` を実行します。

```typescript title="playwright.config.ts"
--8<-- "samples/web-csr/dressca-frontend/consumer/playwright.config.ts:9:12"
```

`url` には、ヘルスチェック API の対応性のプローブ（ `/api/health/datasource` ）を指定します。
対応性のプローブは、データベースへの接続を確認し、異常があれば 503 を返します。
そのため、データベースへの接続を含めてバックエンドアプリの起動が完了してから、テストを開始できます。
ヘルスチェック API の詳細は、 [ヘルスチェック機能の方針](../../../../app-architecture/overview/java-application-processing-system/health-check-policy.md#implementation-policy) を参照してください。

`timeout` には、 Playwright の既定値（ 60 秒）より長い 300 秒を設定します。
`bootRunDev` タスクは、 Gradle デーモンの起動やソースコードのコンパイルを終えてからアプリケーションを起動するため、起動の完了までに時間がかかります。

また、 `fullyParallel` を `false` 、 `workers` を `1` に設定し、テストを単一のワーカーで実行します。
Dressca のバックエンドアプリは、サーバーモードで起動した H2 Database （ `localhost:9092` ）にデータを保持し、テストはすべてこのデータベースを読み書きします。
テストを並列実行すると、複数のテストが同じデータを同時に更新し、互いの結果に影響する可能性があります。
H2 Database をサーバーモードで起動する方法は、 [H2 Database をサーバーモードで起動する設定](./sub-project-settings/web-project-settings.md#h2-database-server-settings) を参照してください。

```typescript title="playwright.config.ts"
--8<-- "samples/web-csr/dressca-frontend/consumer/playwright.config.ts:16:19"
```

## CI 環境でのバックエンド設定 {#backend-settings-on-ci}

Playwright は GitHub Actions などの CI 環境で実行できます。
CI 環境のランナーに、 JDK などバックエンドアプリの実行に必要な環境があるとは限らないため、ワークフロー内で準備する必要があります。

バックエンドアプリに依存しない設定については、 [CI 環境での実行](../vue-js/e2e-test-settings.md#run-on-ci) を参照してください。

以降の設定内容は GitHub Actions を前提としています。

??? info "CI パイプラインの設定例"

    ```yml title=".github/workflows/samples-dressca-consumer-e2e.ci.yml"
    --8<-- ".github/workflows/samples-dressca-consumer-e2e.ci.yml"
    ```

### JDK のインストール {#setup-jdk-on-ci}

`webServer` で起動するバックエンドアプリのビルドと実行には、 JDK が必要です。
`actions/setup-java` で、バックエンドアプリの Toolchain に指定した Java のバージョン（サンプルアプリケーションでは 25 ）の JDK をインストールします。
Toolchain の設定については、 [Java プラグイン](./common-project-settings.md#java-plugin) を参照してください。

```yml title=".github/workflows/samples-dressca-consumer-e2e.ci.yml"
--8<-- ".github/workflows/samples-dressca-consumer-e2e.ci.yml:41:46"
```

`cache` に `'gradle'` を指定すると、 Gradle の依存ライブラリなどがキャッシュされ、次回以降のワークフローの実行時間を短縮できます。

### Gradle ラッパーへの実行権限の付与 {#grant-gradlew-permission-on-ci}

Linux のランナーで `./gradlew` を実行するには、 `gradlew` ファイルに実行権限が必要です。
ランナーは、 Git のリポジトリに記録された実行権限のとおりに `gradlew` をチェックアウトします。
サンプルアプリケーションでは、 Git のリポジトリに `gradlew` の実行権限を記録しています。
あわせて、 Git に記録した実行権限が失われた場合に備えて、ワークフローでも `chmod` コマンドで実行権限を付与します。

```yml title=".github/workflows/samples-dressca-consumer-e2e.ci.yml"
--8<-- ".github/workflows/samples-dressca-consumer-e2e.ci.yml:48:49"
```

Windows で `gradlew` を新しく Git に追加すると、実行権限のない状態で記録されます。
その場合は、以下のコマンドで実行権限を記録してからコミットします。

```shell
git update-index --chmod=+x gradlew
```

`git ls-files -s gradlew` の出力の先頭が `100755` であれば、実行権限が記録されています。
一度記録した実行権限は、 Git for Windows の既定の設定（ `core.fileMode` が `false` ）であれば、 Windows で `gradlew` を編集しても維持されます。

### データベースの準備 {#prepare-database-on-ci}

CI 環境で、外部のデータベースを準備する必要はありません。
`local` プロファイルで起動したバックエンドアプリが、 H2 Database をサーバーモードで起動し、インメモリのデータベースにテーブルと初期データを作成するためです。
`local` プロファイルで読み込む `application-dev.properties` には、以下のように設定します。

```properties title="application-dev.properties"
--8<-- "samples/web-csr/dressca-backend/web-consumer/src/main/resources/application-dev.properties:4:6"
```

- `spring.datasource.hikari.jdbc-url`: サーバーモードで起動した H2 Database の、インメモリのデータベースに接続します。
- `spring.sql.init.mode`: `always` を指定し、アプリケーションの起動時に `schema.sql` と `data.sql` を実行します。

ただし、 Consumer アプリと Admin アプリのバックエンドアプリは、同じ H2 Database （ `localhost:9092` ）を使用します。
同じランナーで両方の E2E テストを同時に実行すると、一方のテストで更新したデータが、他方のテストの結果に影響する可能性があります。
そのため、 Consumer アプリと Admin アプリの E2E テストはワークフローを分け、別のランナーで実行します。
