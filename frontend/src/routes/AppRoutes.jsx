import { Routes, Route, Navigate } from "react-router-dom";
import LoginPage from "../pages/LoginPage.jsx";
import DashboardPage from "../pages/DashboardPage.jsx";
import UsersPage from "../pages/UsersPage.jsx";
import PrivateRoute from "./PrivateRoute.jsx";
import TypesPage from "../pages/TypesPage.jsx";
import ZonesPage from "../pages/ZonesPage.jsx";
import EmplacementsPage from "../pages/EmplacementsPage.jsx";
import ArchivesPage from "../pages/ArchivesPage.jsx";
import DemandesPage from "../pages/DemandesPage.jsx";
import NotificationsPage from "../pages/NotificationsPage.jsx";
import MouvementsPage from "../pages/MouvementsPage.jsx";
import RolesPage from "../pages/RolesPage.jsx";

const AppRoutes = () => {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/login" />} />
      <Route path="/login" element={<LoginPage />} />

      <Route
        path="/dashboard"
        element={
          <PrivateRoute>
            <DashboardPage />
          </PrivateRoute>
        }
      />

      <Route
        path="/notifications"
        element={
          <PrivateRoute>
            <NotificationsPage />
          </PrivateRoute>
        }
      />

      <Route
        path="/archives"
        element={
          <PrivateRoute>
            <ArchivesPage />
          </PrivateRoute>
        }
      />

      <Route
        path="/demandes"
        element={
          <PrivateRoute>
            <DemandesPage />
          </PrivateRoute>
        }
      />

      <Route
        path="/users"
        element={
          <PrivateRoute>
            <UsersPage />
          </PrivateRoute>
        }
      />

      <Route
        path="/roles"
        element={
          <PrivateRoute>
            <RolesPage />
          </PrivateRoute>
        }
      />

      <Route
        path="/types"
        element={
          <PrivateRoute>
            <TypesPage />
          </PrivateRoute>
        }
      />

      <Route
        path="/zones"
        element={
          <PrivateRoute>
            <ZonesPage />
          </PrivateRoute>
        }
      />

      <Route
        path="/mouvements"
        element={
          <PrivateRoute>
            <MouvementsPage />
          </PrivateRoute>
        }
      />

      <Route
        path="/emplacements"
        element={
          <PrivateRoute>
            <EmplacementsPage />
          </PrivateRoute>
        }
      />
    </Routes>
  );
};

export default AppRoutes;