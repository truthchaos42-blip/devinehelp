Set fso = CreateObject("Scripting.FileSystemObject")
Set shell = CreateObject("WScript.Shell")
dir = fso.GetParentFolderName(WScript.ScriptFullName)
electronExe = fso.BuildPath(dir, "node_modules\electron\dist\electron.exe")
shell.CurrentDirectory = dir
shell.Run """" & electronExe & """ """ & dir & """", 1, False
