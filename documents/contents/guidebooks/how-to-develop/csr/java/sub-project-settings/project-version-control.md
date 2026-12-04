---
title: Java 編 （CSR 編）
description: CSR アプリケーションの サーバーサイドで動作する Java アプリケーションの 開発手順を解説します。
---

# プラグイン、依存ライブラリのバージョン定義一元化 {#top}
<!-- cSpell:ignore buildscript projectlombok Dspring libs -->

アプリケーションが使用する各種プラグイン、ツールおよびライブラリのバージョンは、サブプロジェクト間のバージョン齟齬などを防ぐために、 Gradle の [バージョンカタログ :material-open-in-new:](https://docs.gradle.org/current/userguide/version_catalogs.html){ target=_blank } （ `gradle/libs.versions.toml` ）で一元管理します。

バージョンカタログは依存関係の指定を一元管理し、 `gradle.lockfile` は推移的依存関係を含む解決済みバージョンを記録します。
ロックの設定方法は [依存ライブラリのバージョン固定](../common-project-settings.md#dependency-locking) を参照してください。

## バージョンカタログの作成 {#config-version-catalog}

ルートプロジェクト直下の `gradle` ディレクトリに `libs.versions.toml` ファイルを追加してください。
`gradle init` で生成したプロジェクトには、コメントのみのファイルがすでに存在します。
その後以下のように、利用するプラグイン、ツールおよびライブラリのバージョンと、ライブラリ・プラグインの定義を記述します。

```toml title="{ルートプロジェクト}/gradle/libs.versions.toml"
[versions]
# プラグインのバージョン
springBoot = "x.x.x"
springDependencyManagement = "x.x.x"
springdocOpenapiGradlePlugin = "x.x.x"
spotbugsGradlePlugin = "x.x.x"

# 依存ライブラリのバージョン
springdocOpenapi = "x.x.x"

# ツールのバージョン
checkstyle = "x.x.x"
jacoco = "x.x.x"
spotbugs = "x.x.x"

[libraries]
spring-boot-starter-webmvc = { module = "org.springframework.boot:spring-boot-starter-webmvc" }
spring-boot-starter-actuator = { module = "org.springframework.boot:spring-boot-starter-actuator" }
spring-boot-starter-log4j2 = { module = "org.springframework.boot:spring-boot-starter-log4j2" }
spring-boot-starter-webmvc-test = { module = "org.springframework.boot:spring-boot-starter-webmvc-test" }
springdoc-openapi-starter-webmvc-ui = { module = "org.springdoc:springdoc-openapi-starter-webmvc-ui", version.ref = "springdocOpenapi" }
h2database = { module = "com.h2database:h2" }
lombok = { module = "org.projectlombok:lombok" }
slf4j-simple = { module = "org.slf4j:slf4j-simple" }
spotbugs-annotations = { module = "com.github.spotbugs:spotbugs-annotations", version.ref = "spotbugs" }

# ツールもライブラリとして定義しておく。
checkstyle = { module = "com.puppycrawl.tools:checkstyle", version.ref = "checkstyle" }
jacoco = { module = "org.jacoco:org.jacoco.core", version.ref = "jacoco" }
spotbugs = { module = "com.github.spotbugs:spotbugs", version.ref = "spotbugs" }

[plugins]
spring-boot = { id = "org.springframework.boot", version.ref = "springBoot" }
spring-dependency-management = { id = "io.spring.dependency-management", version.ref = "springDependencyManagement" }
springdoc-openapi = { id = "org.springdoc.openapi-gradle-plugin", version.ref = "springdocOpenapiGradlePlugin" }
spotbugs = { id = "com.github.spotbugs", version.ref = "spotbugsGradlePlugin" }
```

!!! info "バージョンを省略したライブラリ定義について"
    `spring-boot-starter-webmvc` のように、 Spring Boot の依存関係管理（ `io.spring.dependency-management` プラグイン）がバージョンを決定するライブラリは、 `version` を指定せず `module` のみを定義します。

!!! tip "バージョンカタログに記載する情報の範囲について"
    バージョンカタログには、ライブラリやプラグインの定義全体（ `module` や `id` と `version.ref` ）を記述してください。
    GitHub が提供する依存関係監視ツール [Dependabot :material-open-in-new:](https://docs.github.com/ja/code-security/dependabot){ target=_blank } は、 `gradle/libs.versions.toml` を更新の対象にできます。

!!! info "エイリアス名とアクセサーの対応"
    エイリアス名の区切り文字（ `-` 、 `_` 、 `.` ）は、ビルドスクリプトでは `.` に変換されたアクセサーとして参照します。
    たとえば、 `spring-boot-starter-webmvc` は `libs.spring.boot.starter.webmvc` 、 `[plugins]` の `spring-boot` は `libs.plugins.spring.boot` 、 `[versions]` の `checkstyle` は `libs.versions.checkstyle` で参照できます。

## ルートプロジェクトの設定 {#config-root-project}

[プロジェクトの共通設定](../common-project-settings.md#common-plugin) で解説した SpotBugs プラグインを、バージョンカタログのエイリアスで宣言します。
あわせて、サブプロジェクトで利用するプラグインを `apply false` 付きで宣言します。
こうすることで、プラグインのバージョンをルートプロジェクトで一元管理し、サブプロジェクトではバージョンを指定せずにプラグインを適用できます。

各サブプロジェクトで共通して利用するライブラリや Checkstyle・SpotBugs・JaCoCo の `toolVersion` も、バージョンカタログを参照する形に修正します。

```groovy title="{ルートプロジェクト}/build.gradle" hl_lines="2-5 10-13 15-16 20 24 30"
plugins {
  alias(libs.plugins.spotbugs) apply false
  alias(libs.plugins.spring.boot) apply false
  alias(libs.plugins.spring.dependency.management) apply false
  alias(libs.plugins.springdoc.openapi) apply false
}

subprojects {
  dependencies {
    annotationProcessor libs.lombok
    testAnnotationProcessor libs.lombok
    compileOnly libs.lombok
    testCompileOnly libs.lombok

    compileOnly libs.spotbugs.annotations
    testCompileOnly libs.spotbugs.annotations
  }

  checkstyle {
    toolVersion = libs.versions.checkstyle.get()
  }

  spotbugs {
    toolVersion = libs.versions.spotbugs.get()
    excludeFilter.set(rootProject.file('フィルタファイルのパス'))
    ignoreFailures = true
  }

  jacoco {
    toolVersion = libs.versions.jacoco.get()
  }
}
```

??? info "ここまでの手順を実行した際の `{ルートプロジェクト}/build.gradle` の例"

    ```groovy title="{ルートプロジェクト}/build.gradle"
    plugins {
      alias(libs.plugins.spotbugs) apply false
      alias(libs.plugins.spring.boot) apply false
      alias(libs.plugins.spring.dependency.management) apply false
      alias(libs.plugins.springdoc.openapi) apply false
    }

    dependencyLocking {
      lockAllConfigurations()
      lockMode = LockMode.STRICT
    }

    subprojects {

      dependencyLocking {
        lockAllConfigurations()
        lockMode = LockMode.STRICT
      }

      apply plugin: 'java'
      apply plugin: 'jacoco'
      apply plugin: 'checkstyle'
      apply plugin: 'com.github.spotbugs'

      compileJava.options.encoding = 'UTF-8'
      compileTestJava.options.encoding = 'UTF-8'
      javadoc.options.encoding = 'UTF-8'

      dependencies {
        // Lombok の設定
        annotationProcessor libs.lombok
        testAnnotationProcessor libs.lombok
        compileOnly libs.lombok
        testCompileOnly libs.lombok

        compileOnly libs.spotbugs.annotations
        testCompileOnly libs.spotbugs.annotations

        // SpotBugsの警告対策
        // https://github.com/spotbugs/spotbugs-gradle-plugin/issues/136
        spotbugsSlf4j libs.slf4j.simple
      }

      test {
        // UTテスト時はtestプロファイルを利用
        jvmArgs=['-Dspring.profiles.active=test']

        useJUnitPlatform()
        finalizedBy jacocoTestReport
      }

      checkstyle {
        toolVersion = libs.versions.checkstyle.get()
      }

      spotbugs {
        toolVersion = libs.versions.spotbugs.get()
        excludeFilter.set(rootProject.file('フィルタファイルのパス'))
        ignoreFailures = true
      }

      spotbugsMain {
        reports {
          // XML 形式のレポートが不要な場合は以下を追加
          xml.required = false
          html {
            required = true
            outputLocation = layout.buildDirectory.file('reports/spotbugs/main.html')
          }
        }
      }

      jacoco {
        toolVersion = libs.versions.jacoco.get()
      }

      jacocoTestReport {
        reports {
          html.required = true
        }
        afterEvaluate {
          classDirectories.setFrom(classDirectories.files.collect {
            fileTree(dir: it, excludes: ['**/xxx/*', '**/yyy.class'])
          })
        }
      }
    }

    tasks.register('allDependencies') {
      group = 'help'
      description = 'ルートおよび全サブプロジェクトの依存関係を解決します。'
      dependsOn tasks.named('dependencies')
      dependsOn subprojects.collect { "${it.path}:dependencies" }
    }
    ```

## サブプロジェクトの設定 {#config-sub-project}

各サブプロジェクトでは、ルートプロジェクトで `apply false` 付きで宣言したプラグインを、バージョンを指定せずに `id` で適用します。
依存ライブラリは、バージョンカタログの `libs` を参照する形に修正します。
以下に、バージョン定義をバージョンカタログに移管した web プロジェクトの `build.gradle` の一部を示します。

```groovy title="web/build.gradle" hl_lines="3-5 9-13 18"
plugins {
  id 'java'
  id 'org.springframework.boot'
  id 'io.spring.dependency-management'
  id 'org.springdoc.openapi-gradle-plugin'
}

dependencies {
  implementation libs.spring.boot.starter.webmvc
  implementation libs.spring.boot.starter.actuator
  implementation libs.spring.boot.starter.log4j2
  implementation libs.springdoc.openapi.starter.webmvc.ui
  implementation libs.h2database

  implementation project(':application-modules')
  implementation project(':system-common')

  testImplementation libs.spring.boot.starter.webmvc.test
}
```

??? info "ここまでの手順を実行した際の `web/build.gradle` の例"

    ```groovy title="web/build.gradle"
    plugins {
      id 'java'
      id 'org.springframework.boot'
      id 'io.spring.dependency-management'
      id 'org.springdoc.openapi-gradle-plugin'
    }

    group = 'プロジェクトのグループ名'
    version = 'x.x.x-SNAPSHOT'
    description = 'プロジェクトの説明'

    repositories {
      mavenCentral()
    }

    dependencies {
      implementation libs.spring.boot.starter.webmvc
      implementation libs.spring.boot.starter.actuator
      implementation libs.spring.boot.starter.log4j2
      implementation libs.springdoc.openapi.starter.webmvc.ui
      implementation libs.h2database
      
      implementation project(':application-modules')
      implementation project(':system-common')

      testImplementation libs.spring.boot.starter.webmvc.test
      // その他、プロジェクトに必要な依存ライブラリは任意で追加してください。
    }

    configurations {
      all {
        exclude group: 'org.springframework.boot', module: 'spring-boot-starter-logging'
      }
    }

    // OpenAPI 仕様書出力の作業ディレクトリを指定する。
    afterEvaluate {
      tasks.named("forkedSpringBootRun") {
        workingDir("$rootDir/api-docs")
      }
    }

    // OpenAPI 仕様書の出力先を指定する。
    openApi {
      apiDocsUrl.set("http://localhost:8080/api-docs")
      outputDir.set(file("$rootDir/api-docs"))
      outputFileName.set("api-specification.json")
    }

    // ビルド時に OpenAPI 仕様書の出力を行うよう設定する。
    build.dependsOn("generateOpenApiDocs")
    ```

バージョン定義一元化を実行した後に、適切にビルドが実行できるかを確認します。
ターミナルを用いてルートプロジェクト直下で以下を実行してください。

```shell title="バックエンドアプリケーションのビルド"
./gradlew build
```
