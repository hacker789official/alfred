; Builds Alfred-Setup-windows-x64.exe from the unpacked portable ZIP.
[Setup]
AppId=AlfredDesktop
AppName=Alfred
AppVersion={#AppVersion}
DefaultDirName={localappdata}\Programs\Alfred
UsePreviousAppDir=yes
PrivilegesRequired=lowest
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
OutputDir=..\..\out
OutputBaseFilename=Alfred-Setup-windows-x64
Compression=lzma2
SolidCompression=yes

[Files]
Source: "..\..\portable\*"; DestDir: "{app}"; Flags: recursesubdirs ignoreversion

[Registry]
Root: HKCU; Subkey: "Software\Alfred\Desktop"; ValueType: string; ValueName: "InstallLocation"; ValueData: "{app}"; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Alfred\Desktop"; ValueType: string; ValueName: "Version"; ValueData: "{#AppVersion}"; Flags: uninsdeletevalue
Root: HKCU; Subkey: "Software\Classes\alfred"; ValueType: string; ValueName: ""; ValueData: "Alfred"; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\alfred"; ValueType: string; ValueName: "URL Protocol"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\alfred\DefaultIcon"; ValueType: string; ValueName: ""; ValueData: """{app}\Alfred.exe"",0"; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\alfred\shell\open\command"; ValueType: string; ValueName: ""; ValueData: """{app}\Alfred.exe"" ""%1"""; Flags: uninsdeletekey

[Icons]
Name: "{autoprograms}\Alfred"; Filename: "{app}\Alfred.exe"
Name: "{autodesktop}\Alfred"; Filename: "{app}\Alfred.exe"

[Run]
Filename: "{app}\Alfred.exe"; Description: "Start Alfred"; Flags: nowait postinstall skipifsilent
