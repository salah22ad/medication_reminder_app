package com.hpp.medicationremimber.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;

import com.hpp.medicationremimber.R;

/**
 * ProgressWebView - WebView مخصص مع مؤشرات التقدم المحسنة
 */
public class ProgressWebView extends WebView {
    
    private View progressBar;
    private View loadingContainer;
    private Animation fadeInAnimation;
    private Animation fadeOutAnimation;
    
    public ProgressWebView(Context context) {
        super(context);
        init(context);
    }
    
    public ProgressWebView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }
    
    public ProgressWebView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(context);
    }
    
    private void init(Context context) {
        // إعداد الرسوم المتحركة
        fadeInAnimation = AnimationUtils.loadAnimation(context, R.anim.fade_in);
        fadeOutAnimation = AnimationUtils.loadAnimation(context, R.anim.fade_out);
        
        // إعداد WebView
        getSettings().setJavaScriptEnabled(true);
        getSettings().setDomStorageEnabled(true);
        getSettings().setAllowFileAccess(true);
        getSettings().setAllowContentAccess(true);
        
        setWebViewClient(new CustomWebViewClient());
        setWebChromeClient(new CustomWebChromeClient());
    }
    
    /**
     * ربط عناصر UI خارجية (progress bar و loading container)
     */
    public void bindProgressElements(View progressBar, View loadingContainer) {
        this.progressBar = progressBar;
        this.loadingContainer = loadingContainer;
    }
    
    /**
     * WebViewClient مخصص مع أحداث التقدم
     */
    private class CustomWebViewClient extends WebViewClient {
        
        @Override
        public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            showProgress();
        }
        
        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            hideProgress();
        }
        
        @Override
        public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
            super.onReceivedError(view, errorCode, description, failingUrl);
            hideProgress();
        }
    }
    
    /**
     * WebChromeClient مخصص مع مؤشرات التحميل
     */
    private class CustomWebChromeClient extends WebChromeClient {
        
        @Override
        public void onProgressChanged(WebView view, int newProgress) {
            super.onProgressChanged(view, newProgress);
            
            if (progressBar instanceof android.widget.ProgressBar) {
                ((android.widget.ProgressBar) progressBar).setProgress(newProgress);
            }
            
            if (newProgress >= 100) {
                hideProgress();
            }
        }
    }
    
    /**
     * عرض مؤشرات التقدم
     */
    private void showProgress() {
        if (loadingContainer != null) {
            loadingContainer.setVisibility(View.VISIBLE);
            loadingContainer.startAnimation(fadeInAnimation);
        }
        
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
            progressBar.startAnimation(fadeInAnimation);
        }
    }
    
    /**
     * إخفاء مؤشرات التقدم
     */
    private void hideProgress() {
        if (loadingContainer != null) {
            loadingContainer.startAnimation(fadeOutAnimation);
            loadingContainer.setVisibility(View.GONE);
        }
        
        if (progressBar != null) {
            progressBar.startAnimation(fadeOutAnimation);
            progressBar.setVisibility(View.GONE);
        }
    }
}