"""54차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
from pathlib import Path
import os

_source = Path(__file__).resolve().parents[1]
if _source.parent.name == '54차':
    PROJECT = _source.parent.parent
elif (_source.parent.name == 'build54' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
    PROJECT = _source.parents[2]
else:
    raise RuntimeError('54차 기준 소스 또는 실제 build54 폴더에서 실행하세요.')
CANONICAL = PROJECT / '54차/source'
BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build54/source')))
DELIVERY = PROJECT / '54차'
def runtime(relative, variable):
    explicit = os.environ.get(variable)
    if explicit:
        return Path(explicit)
    current = PROJECT / relative
    if current.exists():
        return current
    legacy_root = os.environ.get('PXE_LEGACY_ROOT')
    if legacy_root:
        previous = Path(legacy_root) / relative
        if previous.exists():
            return previous
    raise RuntimeError('실제 실행 환경 경로를 지정하세요: ' + variable)
SDK = runtime('코드/NEXTools/android-sdk', 'ANDROID_HOME')
JDK = runtime('work/tools/jdk-17.0.20.1+1', 'JAVA_HOME')
GRADLE = runtime('work/tools/gradle-8.13/bin/gradle.bat', 'PXE_GRADLE')
SIGNING = runtime('코드/NEXSigning', 'NEX_SIGNING_DIR')
