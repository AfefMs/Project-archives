import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { getNotifications } from "../api/notificationApi";

const Topbar = () => {
  const userName = localStorage.getItem("userName") || "Utilisateur";
  const role = localStorage.getItem("role") || "ADMIN";
  const currentUserId = Number(localStorage.getItem("userId"));

  const [notificationsCount, setNotificationsCount] = useState(0);
  const [showProfileMenu, setShowProfileMenu] = useState(false);

  const navigate = useNavigate();
  const menuRef = useRef(null);

  const fetchNotifications = async () => {
    try {
      const response = await getNotifications(0, 100);
      const allNotifications = response.data.content || [];

      let filteredNotifications = allNotifications;

      if (role === "EMPLOYE") {
        filteredNotifications = allNotifications.filter(
          (notif) => notif.utilisateurId === currentUserId
        );
      }

      const unreadCount = filteredNotifications.filter(
        (notif) => notif.lu === false
      ).length;

      setNotificationsCount(unreadCount);
    } catch (error) {
      console.error("Erreur lors du chargement des notifications :", error);
    }
  };

  useEffect(() => {
    fetchNotifications();
  }, [role, currentUserId]);

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (menuRef.current && !menuRef.current.contains(event.target)) {
        setShowProfileMenu(false);
      }
    };

    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, []);

  const handleGoToNotifications = () => {
    navigate("/notifications");
  };

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("role");
    localStorage.removeItem("userName");
    localStorage.removeItem("userEmail");
    localStorage.removeItem("userId");

    window.location.replace("/login");
  };

  const getInitials = (name) => {
    if (!name) return "U";

    const parts = name.trim().split(" ");
    if (parts.length === 1) {
      return parts[0].charAt(0).toUpperCase();
    }

    return (
      parts[0].charAt(0).toUpperCase() +
      parts[parts.length - 1].charAt(0).toUpperCase()
    );
  };

  return (
    <div
      className="d-flex justify-content-between align-items-center px-4 py-3"
      style={{
        backgroundColor: "#8CCB00",
        color: "white",
        borderBottom: "3px solid #2E7D32",
      }}
    >
      {/* Partie gauche */}
      <div>
        <h3 className="mb-0 fw-bold">EL MAZRAA - Archive Management</h3>
        <small>Backoffice de gestion des archives</small>
      </div>

      {/* Partie droite */}
      <div className="d-flex align-items-center gap-4">
        {/* Cloche notifications */}
        <div
          onClick={handleGoToNotifications}
          title="Voir les notifications"
          style={{
            position: "relative",
            fontSize: "24px",
            cursor: "pointer",
            userSelect: "none",
          }}
        >
          🔔
          {notificationsCount > 0 && (
            <span
              style={{
                position: "absolute",
                top: "-8px",
                right: "-12px",
                backgroundColor: "red",
                color: "white",
                borderRadius: "50%",
                minWidth: "22px",
                height: "22px",
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
                fontSize: "12px",
                fontWeight: "bold",
                padding: "2px",
              }}
            >
              {notificationsCount}
            </span>
          )}
        </div>

        {/* Profil utilisateur */}
        <div style={{ position: "relative" }} ref={menuRef}>
          <div
            onClick={() => setShowProfileMenu(!showProfileMenu)}
            className="d-flex align-items-center gap-2"
            style={{
              cursor: "pointer",
              userSelect: "none",
            }}
          >
            {/* Avatar rond */}
            <div
              className="rounded-circle d-flex align-items-center justify-content-center fw-bold"
              style={{
                width: "42px",
                height: "42px",
                backgroundColor: "white",
                color: "#2E7D32",
                fontSize: "15px",
              }}
            >
              {getInitials(userName)}
            </div>

            {/* Nom + rôle */}
            <div style={{ textAlign: "left", lineHeight: "1.2" }}>
              <div className="fw-bold">{userName}</div>
              <small style={{ color: "white" }}>{role}</small>
            </div>
          </div>

          {/* Menu dropdown */}
          {showProfileMenu && (
            <div
              className="shadow"
              style={{
                position: "absolute",
                top: "55px",
                right: 0,
                width: "250px",
                backgroundColor: "white",
                color: "#333",
                borderRadius: "12px",
                padding: "14px",
                zIndex: 2000,
              }}
            >
              <div
                className="d-flex align-items-center gap-3"
                style={{
                  borderBottom: "1px solid #eee",
                  paddingBottom: "10px",
                  marginBottom: "12px",
                }}
              >
                <div
                  className="rounded-circle d-flex align-items-center justify-content-center fw-bold"
                  style={{
                    width: "46px",
                    height: "46px",
                    backgroundColor: "#8CCB00",
                    color: "white",
                    fontSize: "16px",
                  }}
                >
                  {getInitials(userName)}
                </div>

                <div>
                  <div className="fw-bold">{userName}</div>
                  <small className="text-muted">{role}</small>
                </div>
              </div>

              <button className="btn btn-danger w-100" onClick={handleLogout}>
                Se déconnecter
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Topbar;