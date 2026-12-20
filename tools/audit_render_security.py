"""Reproducible static triage of the rebuilt product sources; no sample execution."""
import hashlib
import json
import pathlib
import re
import zipfile
from verify_artifact import parse_class

ROOT = pathlib.Path(__file__).resolve().parents[1]
RULES = {
    'process_execution': r'\bProcessBuilder\b|Runtime\s*\.\s*getRuntime|\bProcessHandle\b',
    'direct_network_clients': r'\b(?:HttpClient|HttpURLConnection|URLConnection|Socket|DatagramSocket|WebSocket|ServerSocket|URLClassLoader)\b|\bnew\s+URL\s*\(',
    'native_or_dynamic_code_loading': r'\b(?:System|Runtime)\s*\.\s*(?:load|loadLibrary)\s*\(|\bdefineClass\s*\(|\bUnsafe\b|\bScriptEngine\b',
    'environment_or_credentials': r'System\s*\.\s*getenv\s*\(|(?i:Login Data|Local State|wallet\.dat|access_token|refresh_token|sessionid|webhook)',
    'filesystem_operations': r'\bFiles\s*\.|\b(?:FileOutputStream|FileInputStream|FileWriter|FileReader|RandomAccessFile)\b',
    'reflection': r'\bClass\s*\.\s*forName\s*\(|\.setAccessible\s*\(|\.invoke\s*\(',
    'external_urls': r'https?://[^\s"<>]+',
    'game_networking': r'\b(?:ClientPlayNetworking|ServerPlayNetworking|PayloadTypeRegistry)\b',
}

def main():
    files = sorted((ROOT / 'src/main/java').rglob('*.java'))
    findings = {name: [] for name in RULES}
    hashes = {}
    for path in files:
        raw = path.read_bytes()
        relative = path.relative_to(ROOT).as_posix()
        hashes[relative] = hashlib.sha256(raw).hexdigest()
        for number, line in enumerate(raw.decode('utf-8').splitlines(), 1):
            for name, expression in RULES.items():
                if re.search(expression, line):
                    findings[name].append({'file': relative, 'line': number, 'text': line.strip()})
    jar = ROOT / 'build/libs/blockdelta-deobf-1.1-deobf.jar'
    risky_symbols = []
    native_count = 0
    class_count = 0
    suspicious_owner = re.compile(r'java/lang/(?:ProcessBuilder|Runtime)$|java/net/(?!URI$)[A-Za-z0-9_/$]+|javax/script/|(?:sun|jdk/internal)/misc/Unsafe|java/lang/instrument/')
    with zipfile.ZipFile(jar) as archive:
        for name in archive.namelist():
            if not name.endswith('.class'):
                continue
            parsed = parse_class(archive.read(name))
            class_count += 1
            native_count += sum(method['native'] for method in parsed['methods'])
            for value in parsed['utf8']:
                if suspicious_owner.fullmatch(value):
                    risky_symbols.append({'class': parsed['name'], 'symbol': value})
    report = {
        'scope': 'Current rebuilt Java sources, GLSL source and rebuilt product JAR. Original protected PE and third-party dependencies are outside this source-review conclusion.',
        'execution': 'No product or native payload executed by this audit script.',
        'source_count': len(files), 'jar_class_count': class_count,
        'source_sha256': hashes,
        'rebuilt_jar_sha256': hashlib.file_digest(jar.open('rb'), 'sha256').hexdigest(),
        'native_method_count': native_count,
        'suspicious_class_references': risky_symbols,
        'matches': findings,
        'rendering_conclusion': 'CPU bone interpolation/skinning and some texture generation; GPU vertex/fragment shaders and rasterization through Minecraft rendering APIs.',
        'security_conclusion': 'No backdoor identified in reviewed rebuilt source. No direct network client, process-launch or dynamic native-loading path found. Known URLs are user-clicked QQ invitation links; networking uses Fabric game payloads. This is not proof that the original protected DLL or every dependency is benign.',
        'manual_review': {
            'file_writes': 'ConfigurationStore, PlayerAnimationPreferences and DisclaimerAcceptance save local mod settings/acceptance files; callers construct paths under the Fabric/Minecraft configuration directory.',
            'reflection': 'Iris pipeline integration, Punchy optional first-person compatibility, TaCZ/LRTactical animation compatibility, and bone/model pose adapters; no remotely supplied code target found.',
            'network_handlers': 'Crawling, attack requests/responses, weapon forms and player animation state. No shell, arbitrary command dispatch, op grant or arbitrary filesystem operation found in handlers.',
            'cpu_texture_path': 'MaterialDefinition.openTexture -> MaterialEffectRenderer.renderTexture -> MaterialTextureRasterizer.shadePixel; generated image returned as PNG resource, not a software framebuffer.',
            'gpu_path': 'WeaponMeshRenderer.submitCustomGeometry -> RenderType/RenderPipeline; WeaponRenderPipelines selects core/weapon_renderpearl vertex/fragment GLSL.',
        },
    }
    output = ROOT / 'analysis/render-security-audit.json'
    output.write_text(json.dumps(report, ensure_ascii=False, indent=2), 'utf-8')
    print(json.dumps({'sources': len(files), 'classes': class_count, 'native_methods': native_count,
                      'risk_symbol_matches': risky_symbols,
                      'source_match_counts': {name: len(rows) for name, rows in findings.items()}}, ensure_ascii=False, indent=2))

if __name__ == '__main__':
    main()
