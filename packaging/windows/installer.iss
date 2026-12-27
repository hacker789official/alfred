; Builds SimplyMusic-Setup-windows-x64.exe from the unpacked portable ZIP.
[Setup]
AppId=SimplyMusicDesktop
AppName=Batcave
AppVersion={#AppVersion}
DefaultDirName={localappdata}\Programs\Batcave
PrivilegesRequired=lowest
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
OutputDir=..\..\out
OutputBaseFilename=SimplyMusic-Setup-windows-x64
Compression=lzma2
SolidCompression=yes

[Files]
Source: "..\..\portable\*"; DestDir: "{app}"; Flags: recursesubdirs ignoreversion

[Icons]
Name: "{autoprograms}\Batcave"; Filename: "{app}\SimplyMusic.exe"
Name: "{autodesktop}\Batcave"; Filename: "{app}\SimplyMusic.exe"

[Run]
Filename: "{app}\SimplyMusic.exe"; Description: "Start Batcave"; Flags: nowait postinstall skipifsilent
