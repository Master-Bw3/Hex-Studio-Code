config.externals = {
    vscode: 'commonjs vscode'
};

config.devtool = 'source-map';
config.mode = 'development';
config.target = 'webworker';
config.resolve.mainFields = ['browser', 'module', 'main'];
config.output = config.output || {};
config.output.filename = 'extension.js';