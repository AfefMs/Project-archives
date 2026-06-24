import { useEffect, useState } from "react";
import DashboardLayout from "../components/DashboardLayout";
import {
  getNotifications,
  deleteNotification,
  markNotificationAsRead,
} from "../api/notificationApi";
import { getUtilisateurs } from "../api/utilisateurApi";

const NotificationsPage = () => {

  const role = localStorage.getItem("role");
  const currentUserId = Number(localStorage.getItem("userId"));

  const [notifications, setNotifications] = useState([]);
  const [utilisateurs, setUtilisateurs] = useState([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const pageSize = 5;

  // ✅ Permissions
  const canMarkAsRead =
    role === "ADMIN" || role === "AGENT_ARCHIVE";

  const canDeleteNotification = role === "ADMIN";

  const fetchNotifications = async (page = 0) => {
    try {
      setLoading(true);
      setError("");

      const response = await getNotifications(page, pageSize);

      setNotifications(response.data.content || []);
      setTotalPages(response.data.totalPages || 0);
      setCurrentPage(response.data.number || 0);

    } catch (err) {
      console.error(err);
      setError("Erreur lors du chargement des notifications");
    } finally {
      setLoading(false);
    }
  };

  const fetchUtilisateurs = async () => {
    try {
      const response = await getUtilisateurs(0, 100);
      setUtilisateurs(response.data.content || []);
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => {
    const loadData = async () => {
      setLoading(true);

      try {
        await fetchNotifications(0);

        if (role === "ADMIN" || role === "AGENT_ARCHIVE") {
          await fetchUtilisateurs();
        }
      } finally {
        setLoading(false);
      }
    };

    loadData();
  }, [role]);

  const handleDelete = async (id) => {
    if (!window.confirm("Voulez-vous vraiment supprimer cette notification ?"))
      return;

    try {
      await deleteNotification(id);
      setSuccess("Notification supprimée avec succès");
      fetchNotifications(currentPage);
    } catch (err) {
      console.error(err);
      setError("Erreur lors de la suppression");
    }
  };

  const handleMarkAsRead = async (id) => {
    try {
      await markNotificationAsRead(id);
      setSuccess("Notification marquée comme lue");
      fetchNotifications(currentPage);
    } catch (err) {
      console.error(err);
      setError("Erreur lors de la mise à jour");
    }
  };

  const getUtilisateurLabel = (utilisateurId) => {
    const user = utilisateurs.find((u) => u.id === utilisateurId);
    return user ? user.nom : "—";
  };

  const filteredNotifications =
    role === "EMPLOYE"
      ? notifications.filter(
          (notification) =>
            Number(notification.utilisateurId) === currentUserId
        )
      : notifications;

  return (
    <DashboardLayout>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold" style={{ color: "#2E7D32" }}>
          Gestion des notifications
        </h2>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}
      {loading && <div className="alert alert-info">Chargement...</div>}

      {!loading && (
        <div className="card shadow-sm border-0">
          <div className="card-body">

            <table className="table table-hover align-middle">
              <thead className="table-light">
                <tr>
                  <th>ID</th>
                  <th>Message</th>
                  <th>Utilisateur</th>
                  <th>Date</th>
                  <th>Lu</th>
                  {(canMarkAsRead || canDeleteNotification) && (
                    <th>Actions</th>
                  )}
                </tr>
              </thead>

              <tbody>
                {filteredNotifications.length > 0 ? (
                  filteredNotifications.map((notification) => (
                    <tr key={notification.id}>
                      <td>{notification.id}</td>
                      <td>{notification.message}</td>

                      <td>
                        {role === "EMPLOYE"
                          ? "Moi"
                          : getUtilisateurLabel(notification.utilisateurId)}
                      </td>

                      <td>
                        {notification.dateNotification?.split("T")[0] || "—"}
                      </td>

                      <td>
                        {notification.lu ? (
                          <span className="badge bg-success">Oui</span>
                        ) : (
                          <span className="badge bg-warning text-dark">Non</span>
                        )}
                      </td>

                      {(canMarkAsRead || canDeleteNotification) && (
                        <td>
                          <div className="d-flex gap-2 align-items-center">

                            {/* ✅ Marquer comme lue (ADMIN + AGENT) */}
                            {canMarkAsRead && !notification.lu && (
                              <button
                                className="btn btn-sm btn-primary"
                                onClick={() =>
                                  handleMarkAsRead(notification.id)
                                }
                              >
                                Marquer comme lue
                              </button>
                            )}

                            {/* ✅ Supprimer (ADMIN uniquement) */}
                            {canDeleteNotification && (
                              <button
                                className="btn btn-sm btn-danger"
                                onClick={() =>
                                  handleDelete(notification.id)
                                }
                              >
                                Supprimer
                              </button>
                            )}

                          </div>
                        </td>
                      )}

                    </tr>
                  ))
                ) : (
                  <tr>
                    <td
                      colSpan={(canMarkAsRead || canDeleteNotification) ? 6 : 5}
                      className="text-center text-muted"
                    >
                      Aucune notification trouvée
                    </td>
                  </tr>
                )}
              </tbody>
            </table>

            {totalPages > 1 && (
              <div className="d-flex justify-content-center align-items-center mt-3 gap-2">
                <button
                  className="btn btn-outline-secondary btn-sm"
                  disabled={currentPage === 0}
                  onClick={() => fetchNotifications(currentPage - 1)}
                >
                  Précédent
                </button>

                <span className="fw-semibold">
                  Page {currentPage + 1} / {totalPages}
                </span>

                <button
                  className="btn btn-outline-secondary btn-sm"
                  disabled={currentPage + 1 >= totalPages}
                  onClick={() => fetchNotifications(currentPage + 1)}
                >
                  Suivant
                </button>
              </div>
            )}

          </div>
        </div>
      )}
    </DashboardLayout>
  );
};

export default NotificationsPage;