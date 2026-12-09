---
title: Java 編 （CSR 編）
description: CSR アプリケーションの サーバーサイドで動作する Java アプリケーションの 開発手順を解説します。
---

# プラグイン、依存ライブラリのバージョン定義一元化 {#top}
<!-- cSpell:ignore buildscript projectlombok Dspring -->

アプリケーションが使用する各種プラグイン、ツールおよびライブラリのバージョンは、サブプロジェクト間のバージョン齟齬などを防ぐために `dependencies.gradle` で一元管理します。

`dependencies.gradle` は依存関係の指定を一元管理し、 `gradle.lockfile` は推移的依存関係を含む解決済みバージョンを記録します。
ロックの設定方法は [依存ライブラリのバージョン固定](../common-project-settings.md#dependency-locking) を参照してください。

## ルートプロジェクトの設定 {#config-root-project}

ルートプロジェクト直下に `dependencies.gradle` ファイルを追加してください。その後以下のように、利用するプラグインとツール、ライブラリのバージョン、ライブラリ定義文字列を変数として定義します。

```groovy title="{ルートプロジェクト}/dependencies.gradle"
ext {
  // プラグインのバージョン
  springBootVersion = 'x.x.x'
  springDependencyManagementVersion = 'x.x.x'
  springdocOpenapiGradlePluginVersion = 'x.x.x'
  spotbugsVersion = 'x.x.x'

  // ツールのバージョン
  checkstyleToolVersion = 'x.x.x'
  spotbugsToolVersion = 'x.x.x'
  jacocoToolVersion = 'x.x.x'

  // 依存ライブラリのバージョン
  springdocOpenapiVersion = 'x.x.x'

  // ライブラリ定義文字列
  supportDependencies = [
    spring_boot_starter_webmvc : 'org.springframework.boot:spring-boot-starter-webmvc',
    spring_boot_starter_actuator : 'org.springframework.boot:spring-boot-starter-actuator',
    spring_boot_starter_log4j2 : 'org.springframework.boot:spring-boot-starter-log4j2',
    spring_boot_starter_webmvc_test : 'org.springframework.boot:spring-boot-starter-webmvc-test',
    springdoc_openapi_starter_webmvc_ui : "org.springdoc:springdoc-openapi-starter-webmvc-ui:$springdocOpenapiVersion",
    h2database : "com.h2database:h2",
    lombok : "org.projectlombok:lombok",
    slf4j : "org.slf4j:slf4j-simple",
    spotbugs_annotations : "com.github.spotbugs:spotbugs-annotations:$spotbugsToolVersion",
  ]
}
```

!!! tip "dependencies.gradle に記載する情報の範囲について"
    `dependencies.gradle` には依存ライブラリのバージョン部分のみを定義してもかまいません。
    しかし、ライブラリ定義文字列全体を変数として定義することで、 GitHub が提供する依存関係監視ツール [Dependabot :material-open-in-new:](https://docs.github.com/ja/code-security/dependabot){ target=_blank } による通知が受けられます。

次に、上記ファイルをルートプロジェクトの `build.gradle` 内の `buildscript` ブロックで読み込みます。これにより、 `dependencies.gradle` の `ext` ブロックで定義した変数が、ルートプロジェクトの `ext` プロパティとして参照できるようになります。
以下に示す `buildscript` ブロックを、ルートプロジェクトの `build.gradle` の先頭に追加してください。

```groovy title="{ルートプロジェクト}/build.gradle"
buildscript {
  apply from: 'dependencies.gradle'
}
```

[プロジェクトの共通設定](../common-project-settings.md#common-plugin) で解説した SpotBugs プラグインのバージョンも、同様に変数を参照する形に修正します。
併せて、各サブプロジェクトで共通して利用するライブラリや Checkstyle・SpotBugs・JaCoCo の `toolVersion` も変数を参照する形に修正します。

<!-- textlint-disable @textlint-ja/no-synonyms -->

!!! info "親プロジェクトのプロパティは `rootProject.ext` で明示的に参照する"
    `subprojects` ブロックや各サブプロジェクトの `build.gradle` から、ルートプロジェクトの `ext` プロパティを `supportDependencies.xxx` や `"${checkstyleToolVersion}"` のように、プロジェクトを指定せずに参照できます。
    これは親プロジェクトのプロパティを暗黙的に遡って解決する書き方で、 Gradle 9.6 以降で非推奨になり、 Gradle 10 で廃止される予定です。
    そのため、 `rootProject.ext.xxx` のようにルートプロジェクトを明示して参照します。
    詳細は [Gradle 公式ドキュメントの移行ガイド :material-open-in-new:](https://docs.gradle.org/9.9.0/userguide/upgrading_version_9.html#deprecated_implicit_lookup_in_parent_projects){ target=_blank } を参照してください。

    なお、サブプロジェクトの `plugins` ブロックからは `rootProject.ext` を参照できません。
    そのため、サブプロジェクトで使用するプラグインのバージョンは、ルートプロジェクトの `plugins` ブロックに `apply false` を付けて指定します。

<!-- textlint-enable @textlint-ja/no-synonyms -->

```groovy title="{ルートプロジェクト}/build.gradle" hl_lines="2-5 10-13 15-16 20 24 30"
plugins {
  id 'com.github.spotbugs' version "${spotbugsVersion}" apply false
  id 'org.springframework.boot' version "${springBootVersion}" apply false
  id 'io.spring.dependency-management' version "${springDependencyManagementVersion}" apply false
  id 'org.springdoc.openapi-gradle-plugin' version "${springdocOpenapiGradlePluginVersion}" apply false
}

subprojects {
  dependencies {
    annotationProcessor rootProject.ext.supportDependencies.lombok
    testAnnotationProcessor rootProject.ext.supportDependencies.lombok
    compileOnly rootProject.ext.supportDependencies.lombok
    testCompileOnly rootProject.ext.supportDependencies.lombok

    compileOnly rootProject.ext.supportDependencies.spotbugs_annotations
    testCompileOnly rootProject.ext.supportDependencies.spotbugs_annotations
  }

  checkstyle {
    toolVersion = "${rootProject.ext.checkstyleToolVersion}"
  }

  spotbugs {
    toolVersion = "${rootProject.ext.spotbugsToolVersion}"
    excludeFilter.set(rootProject.file('フィルタファイルのパス'))
    ignoreFailures = true
  }

  jacoco {
    toolVersion = "${rootProject.ext.jacocoToolVersion}"
  }
}
```

??? info "ここまでの手順を実行した際の `{ルートプロジェクト}/build.gradle` の例"

    ```groovy title="{ルートプロジェクト}/build.gradle"
    buildscript {
      apply from: 'dependencies.gradle'
    }

    plugins {
      id 'com.github.spotbugs' version "${spotbugsVersion}" apply false
      id 'org.springframework.boot' version "${springBootVersion}" apply false
      id 'io.spring.dependency-management' version "${springDependencyManagementVersion}" apply false
      id 'org.springdoc.openapi-gradle-plugin' version "${springdocOpenapiGradlePluginVersion}" apply false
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
        annotationProcessor rootProject.ext.supportDependencies.lombok
        testAnnotationProcessor rootProject.ext.supportDependencies.lombok
        compileOnly rootProject.ext.supportDependencies.lombok
        testCompileOnly rootProject.ext.supportDependencies.lombok

        compileOnly rootProject.ext.supportDependencies.spotbugs_annotations
        testCompileOnly rootProject.ext.supportDependencies.spotbugs_annotations

        // SpotBugsの警告対策
        // https://github.com/spotbugs/spotbugs-gradle-plugin/issues/136
        spotbugsSlf4j rootProject.ext.supportDependencies.slf4j
      }

      test {
        // UTテスト時はtestプロファイルを利用
        jvmArgs=['-Dspring.profiles.active=test']

        useJUnitPlatform()
        finalizedBy jacocoTestReport
      }

      checkstyle {
        toolVersion = "${rootProject.ext.checkstyleToolVersion}"
      }

      spotbugs {
        toolVersion = "${rootProject.ext.spotbugsToolVersion}"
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
        toolVersion = "${rootProject.ext.jacocoToolVersion}"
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

各サブプロジェクトでは、下記のように、プラグインはバージョンを指定せずに記載し、依存ライブラリはルートプロジェクトの `ext` プロパティ（ `rootProject.ext` ）から読み取る形に修正します。
以下に、バージョン定義を `dependencies.gradle` に移管した web プロジェクトの `build.gradle` の一部を示します。

!!! info "Groovy ファイルにおける一重引用符と二重引用符の使い分け"
    Groovy では文字列は一重引用符で囲み、変数を含む文字列は二重引用符で囲んで表現します。
    変数を含む文字列を一重引用符で囲むとエラーが出るため、注意して使い分けてください。

```groovy title="web/build.gradle" hl_lines="2-4 8-12 17"
plugins {
  id 'org.springframework.boot'
  id 'io.spring.dependency-management'
  id 'org.springdoc.openapi-gradle-plugin'
}

dependencies {
  implementation rootProject.ext.supportDependencies.spring_boot_starter_webmvc
  implementation rootProject.ext.supportDependencies.spring_boot_starter_actuator
  implementation rootProject.ext.supportDependencies.spring_boot_starter_log4j2
  implementation rootProject.ext.supportDependencies.springdoc_openapi_starter_webmvc_ui
  implementation rootProject.ext.supportDependencies.h2database

  implementation project(':application-modules')
  implementation project(':system-common')

  testImplementation rootProject.ext.supportDependencies.spring_boot_starter_webmvc_test
}
```

??? info "ここまでの手順を実行した際の `web/build.gradle` の例"

    ```groovy title="web/build.gradle"
    plugins {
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
      implementation rootProject.ext.supportDependencies.spring_boot_starter_webmvc
      implementation rootProject.ext.supportDependencies.spring_boot_starter_actuator
      implementation rootProject.ext.supportDependencies.spring_boot_starter_log4j2
      implementation rootProject.ext.supportDependencies.springdoc_openapi_starter_webmvc_ui
      implementation rootProject.ext.supportDependencies.h2database
      
      implementation project(':application-modules')
      implementation project(':system-common')

      testImplementation rootProject.ext.supportDependencies.spring_boot_starter_webmvc_test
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
