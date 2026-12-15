param([ValidateSet('test','release')][string]$Mode='release')
$ErrorActionPreference='Stop'
$toolRoot=$env:PXE_RUST_TOOL_ROOT
$devShell=$env:PXE_VS_DEVSHELL
if(-not $toolRoot -or -not $devShell){throw 'PXE_RUST_TOOL_ROOT와 PXE_VS_DEVSHELL을 지정하세요.'}
& $devShell -Arch amd64 -HostArch amd64 -SkipAutomaticLocation | Out-Null
$env:RUSTUP_HOME=$toolRoot+'/rustup'
$env:CARGO_HOME=$toolRoot+'/cargo'
$env:PATH=$toolRoot+'/cargo/bin;'+$env:PATH
$env:LIB=$toolRoot+'/windows-sdk/x64/c/um/x64;'+$toolRoot+'/windows-sdk/x64/c/ucrt/x64;'+$env:LIB
Push-Location -LiteralPath $PSScriptRoot
try {
    if($Mode -eq 'test'){ & ($toolRoot+'/cargo/bin/cargo.exe') test }
    else { & ($toolRoot+'/cargo/bin/cargo.exe') build --release }
    if($LASTEXITCODE -ne 0){throw "Rust 빌드 실패: $LASTEXITCODE"}
} finally { Pop-Location }
