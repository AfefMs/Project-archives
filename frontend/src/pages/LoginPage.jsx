import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { login, getCurrentUser } from "../api/authApi";
import "./LoginPage.css";
import logo from "../assets/elmazraa-logo.png";

const LoginPage = () => {
  const [email, setEmail] = useState("");
  const [motDePasse, setMotDePasse] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const response = await login({
        email: email.trim().toLowerCase(),
        motDePasse,
      });

      const token = response.data;

      if (!token) {
        throw new Error("Token manquant");
      }

      localStorage.setItem("token", token);

      const userResponse = await getCurrentUser();
      const user = userResponse.data;

      localStorage.setItem("role", user.role);
      localStorage.setItem("userName", user.nom);
      localStorage.setItem("userEmail", user.email);
      localStorage.setItem("userId", user.id);

      navigate("/dashboard");
    } catch (err) {
      console.error(err);
      setError("Email ou mot de passe incorrect");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-premium-page">
      {/* ✅ AJOUT: décor coeur */}
      <div className="login-heart-decor" />

      <div className="login-premium-overlay">
        <div className="login-premium-card">
          <div className="text-center">
            <div className="logo-wrapper">
              <img src={logo} alt="EL MAZRAA" className="login-premium-logo" />
            </div>

            <div className="login-premium-icon">👤</div>

            <h1 className="login-premium-title">Connexion</h1>
            <p className="login-premium-subtitle">
              Backoffice de gestion des archives
            </p>
          </div>

          {error && (
            <div className="alert alert-danger mt-3 py-2 text-center">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="mt-4">
            <div className="mb-3">
              <label className="login-label">Adresse e-mail</label>
              <input
                type="email"
                className="form-control login-premium-input"
                placeholder="Saisir votre email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>

            <div className="mb-3">
              <label className="login-label">Mot de passe</label>
              <input
                type="password"
                className="form-control login-premium-input"
                placeholder="Saisir votre mot de passe"
                value={motDePasse}
                onChange={(e) => setMotDePasse(e.target.value)}
                required
              />
            </div>

            <div className="text-end mb-4">
              <a href="#" className="login-forgot-link">
                Mot de passe oublié ?
              </a>
            </div>

            <button
              type="submit"
              className="btn login-premium-btn w-100"
              disabled={loading}
            >
              {loading ? "Connexion..." : "Se connecter"}
            </button>
          </form>

          <div className="login-footer-premium text-center mt-4">
            <small>EL MAZRAA • Poulina Group Holding</small>
          </div>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;