// player.js

// --- 1. Stream Authorization Data (MUST be current) ---
const MANIFEST_URL = 'https://jiotvpllive.cdn.jio.com/bpk-tv/Disney_Channel_BTS/output/index.mpd';

// Your confirmed working Cookie value
const COOKIE_VALUE = '__hdnea__=st=1763204691~exp=1763291091~acl=/*~hmac=9bcb808e5c99ccccea5bf6b71d9b6ebb87703126746f29cf9d4df670c6cc149c'; 

// The required User-Agent
const USER_AGENT = 'plaYtv/7.1.3 (Linux;Android 13) ygx/69.1 ExoPlayerLib/824.0';

// --- 2. ClearKey Decryption Data ---
const CLEAR_KEY_CONFIG = {
  // Key ID (KID) : Content Key (KEY)
  '5181d3e6698055578cedc5bfc86b3e56': '3dca7917d8cf9bb7095dc72b48bdcd3c'
};

function initApp() {
  const videoElement = document.getElementById('video');
  const player = new shaka.Player(videoElement);
  
  player.addEventListener('error', (e) => {
    console.error('Shaka Error:', e.detail);
  });

  // 🔑 STEP A: Configure ClearKey DRM
  player.configure({
    drm: {
      clearKeys: CLEAR_KEY_CONFIG,
      // Placeholder server required by EME standards
      servers: { 'org.w3.clearkey': 'http://clearkey-placeholder.com' }
    }
  });

  // 🍪 STEP B: Configure Network Headers (The most critical part)
  // This tells Shaka to inject the custom headers into every request
  player.getNetworkingEngine().registerRequestFilter((type, request) => {
    if (type === shaka.net.RequestType.MANIFEST || type === shaka.net.RequestType.SEGMENT) {
      // Inject the required Cookie
      request.headers['Cookie'] = COOKIE_VALUE;
      
      // Inject the required User-Agent
      request.headers['User-Agent'] = USER_AGENT;
    }
  });

  // 🚀 STEP C: Load the stream
  player.load(MANIFEST_URL)
    .then(() => console.log('Stream loaded.'))
    .catch(error => console.error('Error during load:', error));
}

// Start the application after Shaka is loaded
document.addEventListener('DOMContentLoaded', initApp);