/**
 * Tailwind CSS が提供する関数 --alpha() と --spacing() を含む値です。
 * https://tailwindcss.com/docs/functions-and-directives#functions
 **/
const tailwindFunctionValue = /--(alpha|spacing)\(/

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
    'declaration-property-value-no-unknown': [
      true,
      { ignoreProperties: { '/.*/': [tailwindFunctionValue] } },
    ],
  },
  ignoreFiles: ['dist/**/*', 'coverage/**/*', '**/playwright-report/**/*'],
  overrides: [
    {
      files: ['**/*.vue'],
      /** Vue ファイルの <style> ブロック内を Lint するための設定です。*/
      customSyntax: 'postcss-html',
      rules: {
        /**
         * Vue の <style> ブロックで使う v-bind() を含む値も除外します。
         * stylelint-config-recommended-vue の同じ設定は、トップレベルのこのルールの指定で上書きされるため、ここでも指定します。
         * https://vuejs.org/api/sfc-css-features.html#v-bind-in-css
         **/
        'declaration-property-value-no-unknown': [
          true,
          { ignoreProperties: { '/.*/': [tailwindFunctionValue, /v-bind\(.+\)/] } },
        ],
      },
    },
  ],
}
