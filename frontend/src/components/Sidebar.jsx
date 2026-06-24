import { Link, useLocation } from "react-router-dom";
import logo from "../assets/elmazraa-logo.png";

const Sidebar = () => {
  const role = localStorage.getItem("role") || "ADMIN";
  const location = useLocation();

  const menuItems = {
    ADMIN: [
      { label: "Dashboard", path: "/dashboard" },
      { label: "Utilisateurs", path: "/users" },
      { label: "Archives", path: "/archives" },
      { label: "Types d'archives", path: "/types" },
      { label: "Zones", path: "/zones" },
      { label: "Emplacements", path: "/emplacements" },
      { label: "Demandes", path: "/demandes" },
      { label: "Notifications", path: "/notifications" },
      { label: "Mouvements", path: "/mouvements" },
    ],
    AGENT_ARCHIVE: [
      { label: "Dashboard", path: "/dashboard" },
      { label: "Archives", path: "/archives" },
      { label: "Types d'archives", path: "/types" },
      { label: "Zones", path: "/zones" },
      { label: "Emplacements", path: "/emplacements" },
      { label: "Demandes", path: "/demandes" },
      { label: "Notifications", path: "/notifications" },
      { label: "Mouvements", path: "/mouvements" },
    ],
    EMPLOYE: [
      { label: "Dashboard", path: "/dashboard" },
      { label: "Demandes", path: "/demandes" },
      { label: "Notifications", path: "/notifications" },
    ],
  };

  const items = menuItems[role] || menuItems.EMPLOYE;

  return (
    <div
      style={{
        width: "280px",
        minHeight: "100vh",
        backgroundColor: "#2E7D32",
        color: "white",
        padding: "20px",
      }}
    >
      <div className="text-center mb-4">
        <img
          src={logo}
          alt="EL MAZRAA"
          style={{
            width: "150px",
            height: "auto",
            marginBottom: "10px",
            borderRadius: "10px",
            backgroundColor: "white",
            padding: "5px",
          }}
        />
        <h5 className="fw-bold text-white">EL MAZRAA</h5>
        <small className="text-white">Gestion des Archives</small>
      </div>

      <ul className="nav flex-column">
        {items.map((item, index) => (
          <li key={index} className="nav-item mb-2">
            <Link
              to={item.path}
              className="nav-link text-white rounded px-3 py-2"
              style={{
                backgroundColor:
                  location.pathname === item.path ? "#8CCB00" : "transparent",
                fontWeight: location.pathname === item.path ? "bold" : "normal",
              }}
            >
              {item.label}
            </Link>
          </li>
        ))}
      </ul>
    </div>
  );
};

export default Sidebar;