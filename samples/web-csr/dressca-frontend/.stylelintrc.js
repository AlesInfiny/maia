const tailwindAtRules = [
  'theme',
  'source',
  'utility',
  'variant',
  'custom-variant',
  'apply',
  'reference',
]
const tailwindFunctionValue = /--(alpha|spacing)\(/

export default {
  extends: ['stylelint-config-standard', 'stylelint-config-recommended-vue'],
  rules: {
    'at-rule-no-unknown': [true, { ignoreAtRules: tailwindAtRules }],
    'declaration-property-value-no-unknown': [
      true,
      { ignoreProperties: { '/.*/': [tailwindFunctionValue] } },
    ],
  },
  ignoreFiles: ['dist/**/*', 'coverage/**/*', '**/playwright-report/**/*'],
  overrides: [
    {
      files: ['**/*.vue'],
      customSyntax: 'postcss-html',
      rules: {
        /** stylelint-config-recommended-vue の同じ設定は、トップレベルのこのルールの指定で上書きされるため、ここでも指定します。 */
        'declaration-property-value-no-unknown': [
          true,
          { ignoreProperties: { '/.*/': [tailwindFunctionValue, /v-bind\(.+\)/] } },
        ],
      },
    },
  ],
}
