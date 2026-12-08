---
title: Vue.js 開発手順 （CSR 編）
description: Vue.js を用いた フロントエンドアプリケーションの 開発手順を説明します。
---

# ワークスペースの設定 {#top}

[ブランクプロジェクトの作成](./create-vuejs-blank-project.md) で作成したルートプロジェクトとワークスペースについて、
追加で必要な設定をします。

## ワークスペースの定義 {#definition-workspaces}

ワークスペースの名称は、ルートプロジェクトの package.json の `workspaces` プロパティで定義し、この値はワークスペースの package.json の `name` プロパティと一致している必要があります。
[ブランクプロジェクトの作成](./create-vuejs-blank-project.md) に従って初期設定した場合は、自動的に構成されます。

```json title="package.json（ルート）"
  "workspaces": [
    "workspace-name"
  ]
```

```json title="package.json（ワークスペース）"
{
  "name": "workspace-name",
}
```

## ルートプロジェクトの設定 {#setting-route-project}

CI 時の Node.js や npm のバージョンを設定するために、ルートプロジェクトの package.json に `"engines"` と `"packageManager"` を追加し、適切なバージョンを設定してください。
特別な理由がなければ、最新の LTS バージョンを指定します。
Node.js の LTS バージョンの情報については、 [Node.js リリース :material-open-in-new:](https://nodejs.org/ja/about/previous-releases){ target=_blank } を参照してください。
npm のバージョンには、指定した Node.js のバージョンに同梱されている npm のバージョンを指定します。
以下は、 Node.js v26.14.0 と、同梱されている npm v11.21.3 を指定する例です。

```json title="package.json（ルート）" hl_lines="14-18"
{
  "name": "project-name",
  "version": "1.0.0",
  "description": "",
  "main": "index.js",
  "type": "module",
  "private": true,
  "scripts": {
    "test": "echo \"Error: no test specified\" && exit 1"
  },
  "keywords": [],
  "author": "",
  "license": "ISC",
  "engines": {
    "node": "^26.14.0",
    "npm": "^11.21.3"
  },
  "packageManager": "npm@11.21.3"
}
```

あわせて、[ブランクプロジェクトの作成](./create-vuejs-blank-project.md) で作成したワークスペース直下の package.json の `"engines"` に初期設定されているバージョンも、ルートプロジェクトと同じバージョンに設定してください。

```json title="package.json（ワークスペース）" hl_lines="3-6"
{
  "name": "workspace-name",
  "engines": {
    "node": "^26.14.0",
    "npm": "^11.21.3"
  },
}
```

設定ができたら、ルートプロジェクトの直下で `npm install` を行い、 package-lock.json が更新されることと、 `"engines"` のバージョンに関する警告が出力されないことを確認してください。

## スクリプトの登録 {#register-npm-scripts}

ルートプロジェクトの package.json にスクリプトを登録します。
`-w` オプションでワークスペース名を指定することで、指定したワークスペースの package.json に存在するスクリプトを実行できます。
設定例を下記に示します。

```json title="package.json（ルート）"
{
  "scripts": {
    "lint:ci:workspace-name": "npm run lint:ci -w workspace-name",
    "type-check:workspace-name": "npm run type-check -w workspace-name",
    "build-only:dev:workspace-name": "npm run build-only:dev -w workspace-name",
    "build:prod:workspace-name": "npm run build:prod -w workspace-name",
    "test:unit:workspace-name": "npm run test:unit -w workspace-name",
    "dev:workspace-name": "npm run dev -w workspace-name",
    "mock:workspace-name": "npm run mock -w workspace-name"
  },
}
```

## パッケージの依存関係の管理 {#manage-package-dependency}

パッケージのバージョンは、ルートプロジェクトの package-lock.json で管理されます。各ワークスペースには package-lock.json は作成されません。
パッケージのインストール・バージョン更新は、 npm workspaces を使用しない場合と同様に、各ワークスペースで `npm install` を行います。
しかし、インストールしたパッケージの依存関係は、ルートプロジェクトの package-lock.json に記録されます。
また、各ワークスペースの package.json でバージョンを指定することで、ワークスペース間で異なるバージョンのパッケージを使用できます。

## VS Code 上のワークスペースの設定 {#settings-vscode-workspace}

[ブランクプロジェクトの作成](./create-vuejs-blank-project.md) 時に、各ワークスペースの直下に .vscode フォルダーと設定ファイルが自動的に作成されます。
加えて、 VS Code で mono-repo 構成を扱う場合には、[マルチルートワークスペース :material-open-in-new:](https://code.visualstudio.com/docs/editing/workspaces/multi-root-workspaces){ target=_blank } 機能が役立ちます。
追加でルートプロジェクトの直下に .code-workspace ファイルを作成し、 npm workspaces のワークスペースの単位と、 VS Code のワークスペースの単位が対応するように設定します。
マルチルートワークスペースでは、各ワークスペースのファイルにルートプロジェクトの .vscode/settings.json が適用されません。
すべてのワークスペースに共通する設定（ Stylelint で検査するファイルの種類など）は、 .code-workspace の `settings` に記述します。
設定例を下記に示します。

```json title="サンプルアプリケーションの .code-workspace"
--8<-- "samples/web-csr/dressca-frontend/dressca-frontend.code-workspace"
```
