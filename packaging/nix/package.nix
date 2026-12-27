{ lib, stdenv, appimageTools, fetchurl, glib-networking, makeWrapper, release }:
let
  pname = "simplymusic";
  version = release.version;
  asset = release.linux.${stdenv.hostPlatform.system};
  src = fetchurl { inherit (asset) url hash; };
  contents = appimageTools.extract { inherit pname version src; };
in
appimageTools.wrapType2 {
  inherit pname version src;
  nativeBuildInputs = [ makeWrapper ];
  # alsa-plugins would hide the host's /etc/alsa and its PipeWire configuration in the FHS sandbox.
  extraPkgs = pkgs: with pkgs; [
    gtk3 webkitgtk_4_1 libsoup_3 libsecret dbus glib-networking pipewire
  ];
  profile = ''
    export GIO_EXTRA_MODULES="${glib-networking}/lib/gio/modules''${GIO_EXTRA_MODULES:+:$GIO_EXTRA_MODULES}"
  '';
  extraInstallCommands = ''
    wrapProgram "$out/bin/simplymusic" --set SIMPLYMUSIC_LAUNCHER "$out/bin/simplymusic"
    # Desktops match windows to the entry by app ID, which releases after 14.2.0 changed.
    appId="$(sed -n 's/^StartupWMClass=//p' ${contents}/*.desktop)"
    install -Dm644 ${contents}/*.desktop "$out/share/applications/$appId.desktop"
    sed -i "s|^Exec=.*|Exec=$out/bin/simplymusic %u|" "$out/share/applications/$appId.desktop"
    install -Dm644 ${contents}/SimplyMusic.png $out/share/icons/hicolor/512x512/apps/SimplyMusic.png
  '';
  meta = {
    description = "YouTube Music desktop client";
    homepage = "https://github.com/hacker789official/simply-music";
    license = lib.licenses.gpl3;
    platforms = [ "x86_64-linux" "aarch64-linux" ];
    mainProgram = pname;
  };
}
