let
  nixpkgsVer = "26.05";
  pkgs = import (fetchTarball "https://github.com/NixOS/nixpkgs/archive/${nixpkgsVer}.tar.gz") { config = {}; overlays = []; };
  libs = with pkgs; [
    libpulseaudio
    libGL
    glfw
    openal
    stdenv.cc.cc.lib
  ];
in pkgs.mkShell {
  name = "hextemplate";

  buildInputs = with pkgs; [
    git
    jetbrains.jdk-21
    kotlin
    nodejs
    yarn-berry
    typescript
    typescript-language-server
    vsce
  ] ++ libs;

  LD_LIBRARY_PATH = pkgs.lib.makeLibraryPath libs;
}
