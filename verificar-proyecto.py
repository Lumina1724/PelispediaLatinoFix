from pathlib import Path
root=Path(__file__).resolve().parent
expected=[
    root/'settings.gradle.kts', root/'build.gradle.kts',
    root/'.github/workflows/publicar.yml', root/'PelispediaLatinoFix/build.gradle.kts',
    root/'PelispediaLatinoFix/src/main/kotlin/com/edinson/pelispedialatino/PelispediaLatinoProvider.kt',
    root/'PelispediaLatinoFix/src/main/kotlin/com/edinson/pelispedialatino/PelispediaLatinoPlugin.kt',
]
for f in expected:
    assert f.is_file(),f'Archivo ausente: {f}'
print('Estructura OK; aun no demuestra compilacion ni reproduccion')
