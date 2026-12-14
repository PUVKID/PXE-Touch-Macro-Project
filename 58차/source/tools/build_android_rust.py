"""Build the OCR JNI library for each ABI with the Android NDK linker."""
from pathlib import Path
import os
import shutil
import subprocess
import sys

TARGETS = {
    "arm64-v8a": ("aarch64-linux-android", "aarch64-linux-android30"),
    "x86_64": ("x86_64-linux-android", "x86_64-linux-android30"),
}

def main():
    output = Path(sys.argv[1]).resolve()
    target_dir = output.parent / "ocr-rust-target"
    ndk_value = os.environ.get("PXE_ANDROID_NDK")
    if not ndk_value:
        raise SystemExit("PXE_ANDROID_NDK에 Android NDK 디렉터리를 지정하세요.")
    hosts = list((Path(ndk_value) / "toolchains/llvm/prebuilt").glob("*/bin"))
    if len(hosts) != 1:
        raise SystemExit("Android NDK의 호스트용 LLVM 디렉터리를 확인하세요.")
    clang = hosts[0] / ("clang.exe" if os.name == "nt" else "clang")
    if not clang.is_file():
        raise SystemExit("Android NDK clang 실행 파일을 찾을 수 없습니다.")
    cargo = os.environ.get("PXE_CARGO", "cargo")
    manifest = Path(__file__).resolve().parents[1] / "android-native/Cargo.toml"
    for abi in sys.argv[2:]:
        target, clang_target = TARGETS[abi]
        variables = f"CARGO_TARGET_{target.upper().replace('-', '_')}"
        env = dict(os.environ, **{
            f"{variables}_LINKER": str(clang),
            f"{variables}_RUSTFLAGS": f"-C link-arg=--target={clang_target}",
        })
        subprocess.run([cargo,"build","--release","--offline","--locked","--target",
                        target,"--target-dir",str(target_dir),"--manifest-path",str(manifest)],
                       env=env,check=True)
        path = output / abi / "libpxe_ocr.so"
        path.parent.mkdir(parents=True,exist_ok=True)
        shutil.copyfile(target_dir / target / "release/libpxe_ocr.so",path)

if __name__ == "__main__":
    main()
