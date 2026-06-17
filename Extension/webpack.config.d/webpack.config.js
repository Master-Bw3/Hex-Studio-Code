config.externals = {
    vscode: 'commonjs vscode'
};

config.devtool = 'source-map';
config.output.filename = 'extension.js';
config.target = 'webworker';
config.resolve.mainFields = ['browser', 'module', 'main'];