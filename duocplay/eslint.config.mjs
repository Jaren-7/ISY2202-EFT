
import js from "@eslint/js";
import globals from "globals";

export default [
    {
        ignores: ["target/**", "node_modules/**"]
    },
    {
        files: ["src/main/resources/static/js/**/*.js"],
        languageOptions: {
            ecmaVersion: "latest",
            sourceType: "module",
            globals: globals.browser
        },
        rules: {
            ...js.configs.recommended.rules
        }
    }
];
