export default {
  extends: ['stylelint-config-standard', 'stylelint-config-recommended-vue'],
  rules: {
    'at-rule-no-unknown': [
      true,
      {
        ignoreAtRules: [
          /**
           * Tailwind CSS 固有のアットルール（ディレクティブ）をホワイトリストに登録します。
           * https://tailwindcss.com/docs/functions-and-directives#directives
           **/
          'theme',
          'source',
          'utility',
          'variant',
          'custom-variant',
          'apply',
          'reference',
        ],
      },
    ],
    'function-no-unknown': [
      true,
      {
        ignoreFunctions: [
          /**
           * Tailwind CSS が提供する関数をホワイトリストに登録します。
           * https://tailwindcss.com/docs/functions-and-directives#functions
           **/
          'alpha',
          'spacing',
          /**
           * Vue の <style> ブロックで使う v-bind() をホワイトリストに登録します。
           * stylelint-config-recommended-vue の同じ設定は、このルールの指定で上書きされるため、ここでも登録します。
           * https://vuejs.org/api/sfc-css-features.html#v-bind-in-css
           **/
          'v-bind',
        ],
      },
    ],
  },
  ignoreFiles: ['dist/**/*', 'coverage/**/*', '**/playwright-report/**/*'],
  overrides: [
    {
      files: ['**/*.vue'],
      /** Vue ファイルの <style> ブロック内を Lint するための設定です。*/
      customSyntax: 'postcss-html',
    },
  ],
}
