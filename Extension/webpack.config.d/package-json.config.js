const GeneratePackageJsonPlugin = require('generate-package-json-webpack-plugin');
const fs = require('node:fs');

const basePackageText = fs.readFileSync('./package.json', 'utf8', (err, data) => {
    if (err) {
        console.error(err);
        return;
    }
    console.log(data);
});
const basePackage = JSON.parse(basePackageText);

basePackage.main = "./extension.js";
basePackage.dependencies = undefined;
basePackage.devDependencies = undefined;

config.plugins.push(new GeneratePackageJsonPlugin(basePackage));