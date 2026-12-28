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
; Close a running copy (including one left in the tray) so its files can be replaced.
CloseApplications=force
RestartApplications=no

[InstallDelete]
; Remove the previous version's program files. User data lives elsewhere and is not touched.
Type: filesandordirs; Name: "{app}\app"
Type: filesandordirs; Name: "{app}\runtime"

[Files]
Source: "..\..\portable\*"; DestDir: "{app}"; Flags: recursesubdirs ignoreversion

[Icons]
Name: "{autoprograms}\Alfred"; Filename: "{app}\Alfred.exe"
Name: "{autodesktop}\Alfred"; Filename: "{app}\Alfred.exe"

[Run]
Filename: "{app}\Alfred.exe"; Description: "Start Alfred"; Flags: nowait postinstall skipifsilent

[Code]
// Uninstall the earlier Batcave / Simply Music build, which used a different AppId.
function PrepareToInstall(var NeedsRestart: Boolean): String;
var
  Uninstaller: String;
  ResultCode: Integer;
begin
  Result := '';
  if RegQueryStringValue(HKCU, 'Software\Microsoft\Windows\CurrentVersion\Uninstall\SimplyMusicDesktop_is1',
    'UninstallString', Uninstaller) then
  begin
    Exec(ExpandConstant('{sys}\taskkill.exe'), '/F /IM SimplyMusic.exe', '', SW_HIDE, ewWaitUntilTerminated, ResultCode);
    if not Exec(RemoveQuotes(Uninstaller), '/VERYSILENT /SUPPRESSMSGBOXES /NORESTART', '', SW_HIDE,
      ewWaitUntilTerminated, ResultCode) then
      Log('Could not remove the earlier app');
  end;
end;
