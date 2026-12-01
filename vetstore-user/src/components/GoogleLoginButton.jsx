import React, { useEffect, useState } from 'react';
import { useAuth } from '@/contexts/AuthContext';
import { useNavigate } from 'react-router-dom';

export function GoogleLoginButton() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    // Load Google API
    window.google?.accounts?.id?.initialize({
      client_id: import.meta.env.VITE_GOOGLE_CLIENT_ID,
      callback: handleCredentialResponse,
    });
  }, []);

  const handleCredentialResponse = async (response) => {
    setIsLoading(true);
    try {
      // Decode JWT token from Google
      const base64Url = response.credential.split('.')[1];
      const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
      const jsonPayload = decodeURIComponent(
        atob(base64)
          .split('')
          .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
          .join('')
      );

      const googleUser = JSON.parse(jsonPayload);

      // Create user object
      const userData = {
        id: googleUser.sub,
        email: googleUser.email,
        name: googleUser.name,
        avatar: googleUser.picture,
        provider: 'google',
      };

      // Send to backend for session management (optional)
      try {
        const backendResponse = await fetch(
          `${import.meta.env.VITE_API_BASE_URL}/auth/google-login`,
          {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(userData),
          }
        );

        if (backendResponse.ok) {
          const { token } = await backendResponse.json();
          login(userData, token || response.credential);
        } else {
          login(userData, response.credential);
        }
      } catch (error) {
        console.warn('Backend sync failed:', error);
        login(userData, response.credential);
      }

      navigate('/');
    } catch (error) {
      console.error('Google login error:', error);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div
      id="g_id_onload"
      data-client_id={import.meta.env.VITE_GOOGLE_CLIENT_ID}
      data-callback="handleCredentialResponse"
      style={{ marginTop: '1rem' }}
    >
      <div
        id="g_id_signin"
        data-type="standard"
        data-size="large"
        data-theme="outline"
        data-text="signin_with"
        data-shape="rectangular"
        data-logo_alignment="left"
      />
    </div>
  );
}
