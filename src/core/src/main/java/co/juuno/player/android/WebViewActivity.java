package co.juuno.player.android;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.kaopiz.kprogresshud.KProgressHUD;

import co.juuno.player.android.services.ConnectivityService;
import co.juuno.player.android.services.KonamiCodeService;
import co.juuno.player.android.utils.NetworkStateListener;
import co.juuno.player.android.utils.NetworkUtils;
import co.juuno.player.android.utils.SystemPropertiesUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Base WebView activity that lives in the core library module.
 * App modules extend this with no additional code needed.
 *
 * This activity handles:
 * - WebView setup and configuration
 * - Network connectivity monitoring
 * - Konami code for URL override
 * - Loading spinner
 */
public class WebViewActivity extends FullScreenActivity
        implements KonamiCodeService.KonamiCodeListener,
                   ConnectivityService.ConnectivityListener,
                   NetworkStateListener.NetworkStateCallback {

    private static final String TAG = "WebViewActivity";
    private static final int CONNECTIVITY_CHECK_DELAY_MS = 5000;

    /** Trusted domains for URL allowlist validation. */
    private static final Set<String> TRUSTED_DOMAINS = new HashSet<>(Arrays.asList(
            "d.juuno.co",
            "d.stage.juuno.co",
            "d.mysignage.co",
            "localhost"
    ));

    /** Trusted domain suffix for white-label subdomains. */
    private static final String TRUSTED_DOMAIN_SUFFIX = ".mysignage.co";

    protected Activity activity = WebViewActivity.this;
    public KProgressHUD hud;
    private long backPressed;
    private final KonamiCodeService konamiCodeService = new KonamiCodeService();
    private ConnectivityService connectivityService;
    private String playerUrl = null;
    private NetworkStateListener networkStateListener;
    private boolean bridgeAdded = false;

    // View references
    private WebView webView;
    private TextView versionLabel;
    private TextView connectionStatusLabel;
    private View statusContainer;

    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_view);

        // Initialize view references
        webView = findViewById(R.id.webView);
        versionLabel = findViewById(R.id.versionLabel);
        connectionStatusLabel = findViewById(R.id.connectionStatusLabel);
        statusContainer = findViewById(R.id.statusContainer);

        konamiCodeService.setListener(this);
        connectivityService = new ConnectivityService(this);
        connectivityService.setListener(this);

        playerUrl = getString(R.string.PLAYER_URL);

        // Setup network monitoring
        setupNetworkMonitoring();

        // Set version and IP label
        updateVersionAndIpLabel();

        initViews();
    }

    private void updateVersionAndIpLabel() {
        String versionName = SystemPropertiesUtils.getAppVersion(this);
        String ipAddress = NetworkUtils.getIPAddress();
        String labelText = "Version: " + versionName + "\nIP: " + ipAddress;
        versionLabel.setText(labelText);
        Log.d(TAG, "Updated IP address: " + ipAddress);
    }

    private void setupNetworkMonitoring() {
        networkStateListener = new NetworkStateListener(this);
        networkStateListener.setCallback(this);
        networkStateListener.startMonitoring();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void initViews() {
        // Enable WebView debugging in debug builds (library-compatible check)
        boolean isDebuggable = (getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        WebView.setWebContentsDebuggingEnabled(isDebuggable);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        showLoadingSpinner(activity);
        setupWebView();

        // Start connectivity check after initial delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            connectivityService.checkConnectivity(playerUrl);
        }, CONNECTIVITY_CHECK_DELAY_MS);
    }

    @SuppressLint({"SetJavaScriptEnabled"})
    private void setupWebView() {
        webView.setWebViewClient(new PlayerWebViewClient());
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        webSettings.setTextZoom(100);
        webSettings.setMediaPlaybackRequiresUserGesture(false);

        // Security: Disable file and content access to prevent local file exfiltration.
        webSettings.setAllowFileAccess(false);
        webSettings.setAllowContentAccess(false);

        webView.setInitialScale(100);

        // Get the current UserAgent.
        String defaultUserAgent = webSettings.getUserAgentString();

        // Get app name and version.
        String appName = SystemPropertiesUtils.getAppName(this);
        String appVersion = SystemPropertiesUtils.getAppVersion(this);

        // Construct custom UserAgent.
        String customUserAgent = defaultUserAgent + " " + appName + "Player/" + appVersion;
        Log.d(TAG, "Custom UserAgent: " + customUserAgent);

        // Add Device/SERIAL_NUMBER for players running on branded devices.
        String serialNumber = SystemPropertiesUtils.getSerialNumber();
        if (!serialNumber.isEmpty()) {
            customUserAgent += " " + appName + "Device/" + serialNumber;
        }

        // Set the custom UserAgent.
        webSettings.setUserAgentString(customUserAgent);

        // Note: JavaScript bridge is added in onPageFinished after origin validation.
    }

    @Override
    public boolean dispatchKeyEvent(android.view.KeyEvent event) {
        // Let KonamiCodeService handle the key event
        boolean consumed = konamiCodeService.processKeyEvent(event.getKeyCode(), event.getAction());

        if (consumed) {
            return true; // Key was consumed by Konami code processing
        }

        return super.dispatchKeyEvent(event);
    }

    @Override
    public void onKonamiCodeDetected() {
        showUrlOverrideDialog();
    }

    @Override
    public void onStatusUpdate(String message) {
        showConnectionStatus(message);
    }

    @Override
    public void onConnectionSuccess() {
        hideLoadingSpinner();
        loadWebViewUrl();
    }

    @Override
    public void onConnectionFailed(String errorMessage) {
        // Handle final connection failure if needed
        Log.e(TAG, "Connection failed: " + errorMessage);
    }

    // NetworkStateListener.NetworkStateCallback implementation
    @Override
    public void onNetworkAvailable(Network network) {
        Log.d(TAG, "NetworkStateListener: Network available - " + network);
    }

    @Override
    public void onNetworkCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
        Log.d(TAG, "NetworkStateListener: Network capabilities changed - " + network);
    }

    @Override
    public void onNetworkLost(Network network) {
        Log.d(TAG, "NetworkStateListener: Network lost - " + network);
    }

    @Override
    public void onUpdateIpAddress() {
        Log.d(TAG, "NetworkStateListener: Updating IP address");
        updateVersionAndIpLabel();
    }

    private void showUrlOverrideDialog() {
        EditText input = new EditText(this);
        input.setText(playerUrl);
        input.setSelection(input.getText().length());

        // Add padding to the EditText
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(padding, padding, padding, padding);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle(getString(R.string.URL_OVERRIDE_TITLE))
            .setMessage(getString(R.string.URL_OVERRIDE_MESSAGE))
            .setView(input)
            .setPositiveButton(getString(R.string.SAVE), (dialogInterface, which) -> {
                String newUrl = input.getText().toString().trim();
                if (!newUrl.isEmpty()) {
                    playerUrl = newUrl;
                    showLoadingSpinner(activity);
                    connectivityService.checkConnectivity(playerUrl);
                }
            })
            .setNegativeButton(getString(R.string.CANCEL), null)
            .create();

        // Ensure dialog doesn't get dismissed when clicking outside
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void showConnectionStatus(String message) {
        connectionStatusLabel.setText(message);
        connectionStatusLabel.setVisibility(View.VISIBLE);
    }

    private void hideConnectionStatus() {
        connectionStatusLabel.setVisibility(View.GONE);
    }

    private void hideVersionLabel() {
        versionLabel.setVisibility(View.GONE);
    }

    private void hideStatusContainer() {
        statusContainer.setVisibility(View.GONE);
    }

    private void loadWebViewUrl() {
        Random rand = new Random();
        int upperbound = 100000;
        int randInt = rand.nextInt(upperbound);

        // Use Uri.Builder to safely append query parameters
        // This handles existing query params and proper URL encoding
        Uri.Builder uriBuilder = Uri.parse(playerUrl).buildUpon();
        uriBuilder.appendQueryParameter("v", String.valueOf(randInt));

        // Serial number of the device is added to the URL to detect JuunoPlayer devices. The serial is used to link a
        // specific device to a customer so we can control their device via the Juuno Device Management System.
        String serialNumber = SystemPropertiesUtils.getSerialNumber();
        if (!serialNumber.isEmpty()) {
            uriBuilder.appendQueryParameter("device_serial", serialNumber);
        }

        String url = uriBuilder.build().toString();
        Log.d(TAG, "Loading URL: " + url);

        // Show WebView when we start loading the player
        webView.setVisibility(View.VISIBLE);
        webView.loadUrl(url);
    }

    public void showLoadingSpinner(Context context) {
        if (hud != null && hud.isShowing()) {
            hud.dismiss();
        }
        hud = KProgressHUD.create(context).setStyle(KProgressHUD.Style.SPIN_INDETERMINATE).show();
        hud.setCancellable(false);
    }

    public void hideLoadingSpinner() {
        if (hud != null && hud.isShowing()) {
            hud.dismiss();
        }
    }

    @Override
    public void onBackPressed() {
        // Disable back button on Amazon Signage Sticks
        if (SystemPropertiesUtils.isAmazonSignageStick()) {
            return;
        }

        if (backPressed + 2000 > System.currentTimeMillis()) {
            super.onBackPressed();
        } else {
            Toast.makeText(getBaseContext(), getString(R.string.PRESS_ONCE_AGAIN), Toast.LENGTH_SHORT).show();
            backPressed = System.currentTimeMillis();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (connectivityService != null) {
            connectivityService.cleanup();
        }

        // Stop network monitoring
        if (networkStateListener != null) {
            networkStateListener.stopMonitoring();
        }
    }

    /**
     * Check if a URL is from a trusted origin.
     *
     * @param url The URL to validate.
     * @return true if the URL is from a trusted domain, false otherwise.
     */
    private boolean isTrustedUrl(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }

        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();
            if (host == null) {
                return false;
            }

            String hostLower = host.toLowerCase(java.util.Locale.ROOT);

            // Check exact domain match.
            if (TRUSTED_DOMAINS.contains(hostLower)) {
                return true;
            }

            // Check white-label subdomain suffix (e.g., player-foo.mysignage.co).
            if (hostLower.endsWith(TRUSTED_DOMAIN_SUFFIX)) {
                return true;
            }

            return false;
        } catch (Exception e) {
            Log.e(TAG, "Failed to parse URL for trust validation: " + url, e);
            return false;
        }
    }

    /**
     * Add the JavaScript bridge to the WebView if not already added.
     * Should only be called after origin validation.
     */
    @SuppressLint("AddJavascriptInterface")
    private void addJavascriptBridgeIfNeeded() {
        if (!bridgeAdded) {
            webView.addJavascriptInterface(new JuunoBridge(this), JuunoBridge.BRIDGE_NAME);
            bridgeAdded = true;
            Log.d(TAG, "JavaScript bridge added after origin validation");
        }
    }

    /**
     * WebViewClient for the player.
     * Validates URLs against trusted domain allowlist.
     */
    private class PlayerWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            if (isTrustedUrl(url)) {
                view.loadUrl(url);
            } else {
                Log.w(TAG, "Blocked navigation to untrusted URL: " + url);
            }
            return true;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);

            // Add JavaScript bridge only after confirming we're on a trusted origin.
            if (isTrustedUrl(url)) {
                addJavascriptBridgeIfNeeded();
            }

            hideLoadingSpinner();
            hideStatusContainer();
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
        }
    }
}
