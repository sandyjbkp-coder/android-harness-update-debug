import React, { useState, useEffect } from 'react';

/**
 * App - React frontend for AndroidHarness WebView.
 *
 * Demonstrates JS <-> Native Android communication via AndroidBridge.
 * When AndroidBridge is available (running in Android WebView), calls
 * are forwarded to native. When running in a browser, mock behavior is used.
 */
export default function App() {
  const [deviceInfo, setDeviceInfo] = useState(null);
  const [echoResult, setEchoResult] = useState(null);
  const [bridgeReady, setBridgeReady] = useState(false);
  const [isAndroid, setIsAndroid] = useState(false);

  useEffect(() => {
    // Detect if running in Android WebView with AndroidBridge
    const bridge = (window as any).AndroidBridge;
    if (bridge && typeof bridge.getDeviceInfo === 'function') {
      setIsAndroid(true);
      setBridgeReady(true);

      // Fetch device info from native
      try {
        const info = bridge.getDeviceInfo();
        setDeviceInfo(JSON.parse(info));
      } catch (e) {
        console.warn('Failed to get device info from AndroidBridge:', e);
      }

      // Listen for bridge-ready event injected by AppHtmlInjector
      window.addEventListener('android-bridge-ready', (event: any) => {
        setBridgeReady(true);
        console.log('AndroidBridge ready:', event.detail);
      });
    } else {
      setIsAndroid(false);
      setBridgeReady(true);
    }
  }, []);

  const handleSendData = () => {
    const bridge = (window as any).AndroidBridge;
    if (bridge && typeof bridge.sendData === 'function') {
      const result = bridge.sendData('Hello from React');
      setEchoResult(result);
    } else {
      setEchoResult('Mock: echo: Hello from React');
    }
  };

  const handlePerformAction = () => {
    const bridge = (window as any).AndroidBridge;
    if (bridge && typeof bridge.performAction === 'function') {
      const result = bridge.performAction('test_action', JSON.stringify({ value: 42 }));
      setEchoResult(result);
    } else {
      setEchoResult('Mock: result: test_action|{"value":42}');
    }
  };

  return (
    <div style={{ padding: '20px', fontFamily: 'system-ui, sans-serif', maxWidth: '600px', margin: '0 auto' }}>
      <h1 style={{ color: '#006D6A' }}>AndroidHarness</h1>
      <p>React frontend running in Android WebView</p>

      <div style={{ margin: '20px 0', padding: '16px', background: '#f5f5f5', borderRadius: '8px' }}>
        <h3>Bridge Status</h3>
        <p>
          <strong>Platform:</strong> {isAndroid ? 'Android WebView' : 'Browser (mock)'} <br />
          <strong>AndroidBridge:</strong> {bridgeReady ? 'Ready' : 'Loading...'}
        </p>
        {deviceInfo && (
          <div style={{ marginTop: '12px', fontSize: '14px', color: '#666' }}>
            <strong>Device Info:</strong> {JSON.stringify(deviceInfo)}
          </div>
        )}
      </div>

      <div style={{ margin: '20px 0' }}>
        <button
          onClick={handleSendData}
          style={{ padding: '10px 20px', marginRight: '8px', cursor: 'pointer' }}
        >
          Send Data to Native
        </button>
        <button
          onClick={handlePerformAction}
          style={{ padding: '10px 20px', cursor: 'pointer' }}
        >
          Perform Action
        </button>
      </div>

      {echoResult && (
        <div style={{ margin: '20px 0', padding: '16px', background: '#e8f5e9', borderRadius: '8px' }}>
          <h3>Native Response</h3>
          <p style={{ fontFamily: 'monospace', fontSize: '14px' }}>{echoResult}</p>
        </div>
      )}

      <div style={{ marginTop: '40px', padding: '16px', background: '#fff3e0', borderRadius: '8px', fontSize: '14px', color: '#5d4037' }}>
        <strong>Architecture:</strong> React → AndroidBridge → Native Android<br />
        <strong>Transport:</strong> @JavascriptInterface<br />
        <strong>Security:</strong> Input validation + method whitelisting
      </div>
    </div>
  );
}
