config.externals = {
    vscode: 'commonjs vscode'
};

config.devtool = 'source-map';
config.mode = 'development';
config.output.filename = 'extension.js';
config.target = 'webworker';
config.resolve.mainFields = ['browser', 'module', 'main'];