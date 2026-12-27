; Builds Alfred-Setup-windows-x64.exe from the unpacked portable ZIP.
[Setup]
AppId=AlfredDesktop
AppName=Alfred
AppVersion={#AppVersion}
DefaultDirName={localappdata}\Programs\Alfred
PrivilegesRequired=lowest
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
OutputDir=..\..\out
OutputBaseFilename=Alfred-Setup-windows-x64
Compression=lzma2
SolidCompression=yes

[Files]
Source: "..\..\portable\*"; DestDir: "{app}"; Flags: recursesubdirs ignoreversion

[Icons]
Name: "{autoprograms}\Alfred"; Filename: "{app}\Alfred.exe"
Name: "{autodesktop}\Alfred"; Filename: "{app}\Alfred.exe"

[Run]
Filename: "{app}\Alfred.exe"; Description: "Start Alfred"; Flags: nowait postinstall skipifsilent
