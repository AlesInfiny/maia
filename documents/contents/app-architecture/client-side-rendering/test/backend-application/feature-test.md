---
title: CSR 編 - テスト
description: バックエンドアプリケーションのテスト方針について解説します。
---

# UT1（機能内結合テスト） {#top}

バックエンドアプリケーションでは、 UT1（機能内結合テスト）として Web API テストを行います。
Web API テストでは、プレゼンテーション層からデータベースまでを一気通貫にテストします。
ただし、 CI/CD パイプライン上で繰り返し実行するため、外部サービスに依存する箇所はモック化します。

## Web API テストの目的 {#purpose}

- [UT0](unit-test.md) でテストしたクラスやメソッドを組み合わせて、単一の業務機能が仕様通りに動作することを確認します
- プレゼンテーション層からデータベースまでを結合し、 Web API ごとの動作を検証します。

## Web API テストで利用するツール {#testing-tools}

上記の目的を達成するため、 AlesInfiny Maia OSS Edition （以降、 AlesInfiny Maia）では以下のテストフレームワークを用いて Web API テストを行います。

- [JUnit :material-open-in-new:](https://junit.org/){ target=_blank }
    - Java のテストフレームワークです。
- [Spring Test :material-open-in-new:](https://spring.pleiades.io/spring-framework/reference/testing.html){ target=_blank }
    - Spring で構築したアプリケーションのテストを実行するためのツールセットです。
    - 主に Spring Boot アプリケーションのランタイムを Web API テスト用に初期化するため使用します。
- [H2 :material-open-in-new:](https://www.h2database.com/html/main.html){ target=_blank }
    - テスト用のデータベースエンジンとして使用します。
    - インメモリデータベースであり、高速に動作する特徴があります。

## Web API テストのテスト対象 {#testing-targets}

Web API テストでは、プレゼンテーション層からデータベースまで、すべての層を対象とした機能性を確認します。
ただし、メールサービスや帳票の紙出力など、繰り返し何度も実行することがコスト上・運用上の問題となる箇所は、外部への依存関係がなくてもモック化することを検討してください。

## Web API テストの実行方法 {#testing-method}

AlesInfiny Maia の CSR 方式のバックエンドアプリケーションは、 Spring Boot を用いた Web API のアプリケーションです。
Web API テストでは、 Web API のリクエストを疑似的に再現し、アプリケーションを実行し、レスポンスを検証します。
Web API のリクエスト送信は、 Spring Test の [MockMvc :material-open-in-new:](https://spring.pleiades.io/spring-framework/reference/testing/mockmvc.html){ target=_blank } を活用します。
テストフレームワークは JUnit を利用します。

テストが実行環境に依存しないように、データベースはインメモリの H2 を利用します。
各テストケースの処理開始時に、そのテストで利用するデータベースを構築します。

[UT0](unit-test.md) で確認済みの仕様は、 Web API テストで改めて確認しません。
層の間で結合をしたときのアプリケーションの動作を重点的に確認するようにします。
