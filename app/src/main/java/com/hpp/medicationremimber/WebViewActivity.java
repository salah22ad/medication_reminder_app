package com.hpp.medicationremimber;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceError;
import android.webkit.WebResourceResponse;
import android.webkit.SslErrorHandler;
import android.net.http.SslError;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.util.Locale;

import com.hpp.medicationremimber.R;

/**
 * WebViewActivity - عرض صفحات الويب داخل التطبيق مع دعم الوضعين والفئات اللغوية
 * 
 * المميزات:
 * - عرض صفحات HTML محلية ومحمية
 * - دعم الوضعين الفاتح والداكن
 * - دعم RTL للعربية
 * - تحميل محسن مع مؤشرات التقدم
 * - تحديث سواب مع إعدادات مخصصة
 */
public class WebViewActivity extends AppCompatActivity {
    
    // UI Components
    private WebView webView;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private Toolbar toolbar;
    
    // Constants
    private static final String EXTRA_URL = "extra_url";
    private static final String EXTRA_TITLE = "extra_title";
    private static final String EXTRA_HTML_CONTENT = "extra_html_content";
    private static final String EXTRA_PAGE_TYPE = "extra_page_type";
    
    // Page Types
    public static final String PAGE_TYPE_APP_GUIDE = "app_guide";
    public static final String PAGE_TYPE_PRIVACY_POLICY = "privacy_policy";
    public static final String PAGE_TYPE_TERMS_OF_USE = "terms_of_use";
    public static final String PAGE_TYPE_ACCOUNT_DELETION = "account_deletion";
    
    private String pageType;
    private String pageTitle;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_view);
        
        initializeViews();
        setupToolbar();
        setupWebView();
        setupSwipeRefresh();
        
        loadPageContent();
    }
    
    /**
     * تهيئة عناصر الواجهة
     */
    private void initializeViews() {
        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        toolbar = findViewById(R.id.toolbar);
    }
    
    /**
     * إعداد شريط الأدوات
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        
        // الحصول على نوع الصفحة والعنوان من Intent
        pageType = getIntent().getStringExtra(EXTRA_PAGE_TYPE);
        pageTitle = getIntent().getStringExtra(EXTRA_TITLE);
        
        if (pageTitle != null) {
            getSupportActionBar().setTitle(pageTitle);
        } else {
            setDefaultTitle();
        }
        
        // تطبيق الترجمة الفورية لشريط الأدوات
        applyRTLSupport();
    }
    
    /**
     * تعيين العنوان الافتراضي حسب نوع الصفحة
     */
    private void setDefaultTitle() {
        String title;
        String currentLang = Locale.getDefault().getLanguage();
        
        switch (pageType != null ? pageType : "") {
            case PAGE_TYPE_APP_GUIDE:
                if (currentLang.equals("ar")) title = "دليل استخدام التطبيق";
                else if (currentLang.equals("es")) title = "Guía de la Aplicación";
                else if (currentLang.equals("fr")) title = "Guide de l'Application";
                else title = "App Guide";
                break;
                
            case PAGE_TYPE_PRIVACY_POLICY:
                if (currentLang.equals("ar")) title = "سياسة الخصوصية";
                else if (currentLang.equals("es")) title = "Política de Privacidad";
                else if (currentLang.equals("fr")) title = "Politique de Confidentialité";
                else title = "Privacy Policy";
                break;
                
            case PAGE_TYPE_TERMS_OF_USE:
                if (currentLang.equals("ar")) title = "شروط الاستخدام";
                else if (currentLang.equals("es")) title = "Términos de Uso";
                else if (currentLang.equals("fr")) title = "Conditions d'Utilisation";
                else title = "Terms of Use";
                break;
                
            case PAGE_TYPE_ACCOUNT_DELETION:
                if (currentLang.equals("ar")) title = "حذف الحساب";
                else if (currentLang.equals("es")) title = "Eliminación de Cuenta";
                else if (currentLang.equals("fr")) title = "Suppression de Compte";
                else title = "Account Deletion";
                break;
                
            default:
                title = "المحتوى";
                break;
        }
        
        getSupportActionBar().setTitle(title);
    }
    
    /**
     * إعداد WebView مع الإعدادات المحسنة
     */
    private void setupWebView() {
        // إعداد WebView
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowContentAccess(true);
        webView.getSettings().setAllowFileAccessFromFileURLs(true);
        webView.getSettings().setAllowUniversalAccessFromFileURLs(true);
        webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        
        // إعداد WebViewClient للروابط الداخلية
        webView.setWebViewClient(new CustomWebViewClient());
        
        // إعداد WebChromeClient لتحميل أفضل
        webView.setWebChromeClient(new WebChromeClient());
        
        // منع التمرير العمودي في الحاوي الأب
        webView.setOnScrollChangeListener((View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) -> {
            if (swipeRefreshLayout != null) {
                swipeRefreshLayout.setEnabled(scrollY == 0);
            }
        });
    }
    
    /**
     * إعداد SwipeRefreshLayout مع إعدادات مخصصة
     */
    private void setupSwipeRefreshLayout() {
        swipeRefreshLayout.setColorSchemeResources(
            R.color.primary,
            R.color.secondary,
            R.color.accent,
            R.color.primary_variant
        );
        
        swipeRefreshLayout.setOnRefreshListener(() -> {
            webView.reload();
        });
    }
    
    /**
     * تحميل محتوى الصفحة حسب النوع
     */
    private void loadPageContent() {
        String htmlContent = getIntent().getStringExtra(EXTRA_HTML_CONTENT);
        String url = getIntent().getStringExtra(EXTRA_URL);
        
        progressBar.setVisibility(View.VISIBLE);
        
        if (htmlContent != null) {
            // عرض محتوى HTML محلي
            loadLocalHtmlContent(htmlContent);
        } else if (url != null) {
            // تحميل من URL خارجي
            webView.loadUrl(url);
        } else {
            // تحميل المحتوى حسب نوع الصفحة
            loadContentByType();
        }
    }
    
    /**
     * تحميل محتوى محلي HTML
     */
    private void loadLocalHtmlContent(String htmlContent) {
        webView.loadDataWithBaseURL(
            "file:///android_asset/",
            htmlContent,
            "text/html",
            "UTF-8",
            null
        );
    }
    
    /**
     * تحميل المحتوى حسب نوع الصفحة
     */
    private void loadContentByType() {
        String currentLang = Locale.getDefault().getLanguage();
        String fileName = getUnifiedFileNameByPageType(pageType);
        
        try {
            loadAssetContent(fileName);
        } catch (Exception e) {
            // في حالة عدم وجود الملف الموحد، استخدم النظام القديم
            try {
                String fallbackFileName = getFileNameByPageType(pageType, currentLang);
                loadAssetContent(fallbackFileName);
            } catch (Exception e2) {
                // كآخر محاولة، استخدم الإنجليزية كافتراضية
                try {
                    String defaultFileName = getFileNameByPageType(pageType, "en");
                    loadAssetContent(defaultFileName);
                } catch (Exception e3) {
                    showErrorAndFinish();
                }
            }
        }
    }
    
    /**
     * الحصول على اسم الملف الموحد حسب نوع الصفحة
     */
    private String getUnifiedFileNameByPageType(String pageType) {
        switch (pageType) {
            case PAGE_TYPE_TERMS_OF_USE:
                return "html/terms_of_use_unified.html";
            case PAGE_TYPE_ACCOUNT_DELETION:
                return "html/account_deletion_info.html";
            // سيتم إضافة المزيد من الصفحات الموحدة لاحقاً
            default:
                return null; // سيتم استخدام النظام القديم
        }
    }
    
    /**
     * تحميل محتوى من assets
     */
    private void loadAssetContent(String fileName) {
        String htmlContent = loadAssetFile(fileName);
        loadLocalHtmlContent(htmlContent);
    }
    
    /**
     * تحميل ملف من مجلد assets
     */
    private String loadAssetFile(String fileName) {
        try {
            java.io.InputStream inputStream = getAssets().open(fileName);
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(inputStream));
            StringBuilder stringBuilder = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line).append("\n");
            }
            
            reader.close();
            inputStream.close();
            
            return stringBuilder.toString();
        } catch (java.io.IOException e) {
            e.printStackTrace();
            return "<html><body><h1 style='color: #dc3545; text-align: center; margin-top: 50px;'>خطأ في تحميل المحتوى</h1><p style='text-align: center; color: #6c757d;'>يرجى المحاولة مرة أخرى لاحقاً</p></body></html>";
        }
    }
    
    /**
     * الحصول على اسم الملف حسب نوع الصفحة واللغة
     */
    private String getFileNameByPageType(String pageType, String language) {
        String baseName;
        
        switch (pageType) {
            case PAGE_TYPE_APP_GUIDE:
                baseName = "app_guide";
                break;
            case PAGE_TYPE_PRIVACY_POLICY:
                baseName = "privacy_policy";
                break;
            case PAGE_TYPE_TERMS_OF_USE:
                baseName = "terms_of_use";
                break;
            case PAGE_TYPE_ACCOUNT_DELETION:
                baseName = "account_deletion";
                break;
            default:
                baseName = "content";
                break;
        }
        
        return "html/" + baseName + "_" + language + ".html";
    }
    
    /**
     * عرض خطأ والانتهاء
     */
    private void showErrorAndFinish() {
        Toast.makeText(this, "خطأ في تحميل المحتوى", Toast.LENGTH_SHORT).show();
        finish();
    }
    
    /**
     * تطبيق دعم RTL
     */
    private void applyRTLSupport() {
        String currentLang = Locale.getDefault().getLanguage();
        if (currentLang.equals("ar")) {
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_arrow_back_rtl);
        }
    }
    
    /**
     * WebViewClient مخصص
     */
    private class CustomWebViewClient extends WebViewClient {
        
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            return false; // السماح بتحميل الروابط في نفس WebView
        }
        
        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            progressBar.setVisibility(View.GONE);
            swipeRefreshLayout.setRefreshing(false);
        }
        
        @Override
        public void onReceivedError(WebView view, WebResourceError error) {
            super.onReceivedError(view, error);
            progressBar.setVisibility(View.GONE);
            swipeRefreshLayout.setRefreshing(false);
            
            String errorMessage = "خطأ في تحميل الصفحة";
            if (Locale.getDefault().getLanguage().equals("en")) {
                errorMessage = "Error loading page";
            } else if (Locale.getDefault().getLanguage().equals("es")) {
                errorMessage = "Error al cargar la página";
            } else if (Locale.getDefault().getLanguage().equals("fr")) {
                errorMessage = "Erreur de chargement de la page";
            }
            
            Toast.makeText(WebViewActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
        }
        
        @Override
        public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
            handler.proceed(); // السماح بالشهادات غير الموثوقة للأخطاء التجريبية
        }
        
        @Override
        public void onReceivedHttpError(WebView view, WebResourceRequest request, 
                                       WebResourceResponse errorResponse) {
            super.onReceivedHttpError(view, request, errorResponse);
            // تسجيل أخطاء HTTP للتطوير
        }
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        webView.onPause();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
    }
    
    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
    
    /**
     * أدوات مساعدة لإطلاق Activity
     */
    public static void startAppGuide(Activity activity) {
        startWebViewActivity(activity, PAGE_TYPE_APP_GUIDE);
    }
    
    public static void startPrivacyPolicy(Activity activity) {
        startWebViewActivity(activity, PAGE_TYPE_PRIVACY_POLICY);
    }
    
    public static void startTermsOfUse(Activity activity) {
        startWebViewActivity(activity, PAGE_TYPE_TERMS_OF_USE);
    }
    
    public static void startAccountDeletion(Activity activity) {
        startWebViewActivity(activity, PAGE_TYPE_ACCOUNT_DELETION);
    }
    
    private static void startWebViewActivity(Activity activity, String pageType) {
        activity.startActivity(new Intent(activity, WebViewActivity.class)
            .putExtra(EXTRA_PAGE_TYPE, pageType));
    }
    
    public static void startWithUrl(Activity activity, String url, String title) {
        activity.startActivity(new Intent(activity, WebViewActivity.class)
            .putExtra(EXTRA_URL, url)
            .putExtra(EXTRA_TITLE, title));
    }
}