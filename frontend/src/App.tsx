import { BrowserRouter, Routes, Route, Link } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { ListPoliciesPage } from './pages/ListPoliciesPage';
import { CreatePolicyPage } from './pages/CreatePolicyPage';
import { EditPolicyPage } from './pages/EditPolicyPage';
import { PolicyDetailPage } from './pages/PolicyDetailPage';
import { ToastProvider } from './components/ToastContext';
import { AuthProvider } from './auth/AuthContext';
import { initKeycloak, getUsername, getRoles, logout, hasRole } from './auth/keycloak';

function App() {
  const [authenticated, setAuthenticated] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    initKeycloak()
      .then((auth) => {
        setAuthenticated(auth);
        setLoading(false);
      })
      .catch(/* istanbul ignore next -- requires Keycloak failure */ () => setLoading(false));
  }, []);

  if (loading) {
    return <div className="page-container">Loading...</div>;
  }

  /* istanbul ignore next -- requires Keycloak failure */
  if (!authenticated) {
    return <div className="page-container">Authentication failed. Please try again.</div>;
  }

  const username = getUsername();
  const roles = getRoles().filter(r => ['ADMIN', 'UNDERWRITER', 'READER'].includes(r));
  const canWrite = hasRole('UNDERWRITER') || hasRole('ADMIN');

  return (
    <BrowserRouter>
      <AuthProvider canWrite={canWrite}>
        <ToastProvider>
          <header className="app-header">
            <Link to="/" className="app-header__title">Insurance Policies</Link>
            <nav className="app-header__nav" aria-label="Main navigation">
              <Link to="/" className="app-header__link">Policies</Link>
              {canWrite && <Link to="/policies/new" className="app-header__link">New Policy</Link>}
              <span className="app-header__user">
                {username} ({roles.join(', ')})
              </span>
              <button onClick={logout} className="app-header__logout">Logout</button>
            </nav>
          </header>
          <main className="page-container">
            <Routes>
              <Route path="/" element={<ListPoliciesPage />} />
              {canWrite && <Route path="/policies/new" element={<CreatePolicyPage />} />}
              <Route path="/policies/:id" element={<PolicyDetailPage />} />
              {canWrite && <Route path="/policies/:id/edit" element={<EditPolicyPage />} />}
            </Routes>
          </main>
        </ToastProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
