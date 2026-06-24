import { useEffect, useState } from "react";
import DashboardLayout from "../components/DashboardLayout";
import { getArchives } from "../api/archiveApi";
import { getDemandesList } from "../api/demandeArchiveApi";
import { getNotificationsList } from "../api/notificationApi";
import { getUtilisateursList } from "../api/utilisateurApi";
import { getMouvementsList } from "../api/mouvementApi";

const DashboardPage = () => {
  const [archives, setArchives] = useState([]);
  const [demandes, setDemandes] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [utilisateurs, setUtilisateurs] = useState([]);
  const [mouvements, setMouvements] = useState([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const role = localStorage.getItem("role") || "EMPLOYE";
  const currentUserId = Number(localStorage.getItem("userId"));

  useEffect(() => {
    const loadData = async () => {
      setLoading(true);
      setError("");

      try {
        // ✅ Chargement des données visibles pour tous les rôles
        const archivesResponse = await getArchives(0, 1000);
        const demandesData = await getDemandesList(0, 1000);
        const notificationsData = await getNotificationsList(0, 1000);

        const loadedArchives = archivesResponse.data.content || [];
        const loadedDemandes = Array.isArray(demandesData) ? demandesData : [];
        const loadedNotifications = Array.isArray(notificationsData)
          ? notificationsData
          : [];

        setArchives(loadedArchives);
        setDemandes(loadedDemandes);

        // ✅ EMPLOYE : ne garde que ses propres notifications / demandes
        if (role === "EMPLOYE") {
          setNotifications(
            loadedNotifications.filter(
              (n) => Number(n.utilisateurId) === currentUserId
            )
          );

          setUtilisateurs([]);
          setMouvements([]);
        } else {
          setNotifications(loadedNotifications);

          // ✅ ADMIN / AGENT_ARCHIVE : chargement des utilisateurs + mouvements
          const utilisateursData = await getUtilisateursList(0, 1000);
          const mouvementsData = await getMouvementsList(0, 1000);

          setUtilisateurs(Array.isArray(utilisateursData) ? utilisateursData : []);
          setMouvements(Array.isArray(mouvementsData) ? mouvementsData : []);
        }
      } catch (err) {
        console.error("Erreur dashboard :", err);
        setError("Erreur lors du chargement du dashboard");
      } finally {
        setLoading(false);
      }
    };

    loadData();
  }, [role, currentUserId]);

  const filteredDemandes =
    role === "EMPLOYE"
      ? demandes.filter((d) => Number(d.demandeurId) === currentUserId)
      : demandes;

  const unreadNotifications = notifications.filter((n) => n.lu === false);
  const pendingDemandes = filteredDemandes.filter(
    (d) => d.statut === "EN_ATTENTE"
  );
  const availableArchives = archives.filter((a) => a.disponible === true);

  return (
    <DashboardLayout>
      <div className="mb-4">
        <h1 className="fw-bold" style={{ color: "#2E7D32" }}>
          Tableau de bord
        </h1>
        <p className="text-muted">
          Vue globale du système de gestion des archives.
        </p>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}
      {loading && (
        <div className="alert alert-info">Chargement du dashboard...</div>
      )}

      {!loading && (
        <div className="row g-4">
          {(role === "ADMIN" || role === "AGENT_ARCHIVE") && (
            <>
              <div className="col-md-4">
                <div className="card shadow-sm border-0 h-100">
                  <div className="card-body">
                    <h5 className="text-muted">Archives</h5>
                    <h2 className="fw-bold text-success">{archives.length}</h2>
                    <small className="text-muted">
                      Total des archives enregistrées
                    </small>
                  </div>
                </div>
              </div>

              <div className="col-md-4">
                <div className="card shadow-sm border-0 h-100">
                  <div className="card-body">
                    <h5 className="text-muted">Archives disponibles</h5>
                    <h2 className="fw-bold text-success">
                      {availableArchives.length}
                    </h2>
                    <small className="text-muted">
                      Archives actuellement disponibles
                    </small>
                  </div>
                </div>
              </div>
            </>
          )}

          <div className="col-md-4">
            <div className="card shadow-sm border-0 h-100">
              <div className="card-body">
                <h5 className="text-muted">Demandes en attente</h5>
                <h2 className="fw-bold text-warning">
                  {pendingDemandes.length}
                </h2>
                <small className="text-muted">Demandes à traiter</small>
              </div>
            </div>
          </div>

          <div className="col-md-4">
            <div className="card shadow-sm border-0 h-100">
              <div className="card-body">
                <h5 className="text-muted">Notifications non lues</h5>
                <h2 className="fw-bold text-danger">
                  {unreadNotifications.length}
                </h2>
                <small className="text-muted">
                  Notifications en attente de lecture
                </small>
              </div>
            </div>
          </div>

          {(role === "ADMIN" || role === "AGENT_ARCHIVE") && (
            <>
              <div className="col-md-4">
                <div className="card shadow-sm border-0 h-100">
                  <div className="card-body">
                    <h5 className="text-muted">Utilisateurs</h5>
                    <h2 className="fw-bold text-primary">
                      {utilisateurs.length}
                    </h2>
                    <small className="text-muted">Comptes utilisateurs</small>
                  </div>
                </div>
              </div>

              <div className="col-md-4">
                <div className="card shadow-sm border-0 h-100">
                  <div className="card-body">
                    <h5 className="text-muted">Mouvements</h5>
                    <h2 className="fw-bold text-info">{mouvements.length}</h2>
                    <small className="text-muted">
                      Nombre de mouvements enregistrés
                    </small>
                  </div>
                </div>
              </div>
            </>
          )}
        </div>
      )}
    </DashboardLayout>
  );
};

export default DashboardPage;