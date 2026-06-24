import { useEffect, useState } from "react";
import DashboardLayout from "../components/DashboardLayout";
import {
  getDemandes,
  createDemande,
  deleteDemande,
  validerDemande,
  refuserDemande,
} from "../api/demandeArchiveApi";
import { getArchives } from "../api/archiveApi";

const DemandesPage = () => {

  const role = localStorage.getItem("role") || "EMPLOYE";
  const isEmployee = role === "EMPLOYE";
  const canManage = role === "ADMIN" || role === "AGENT_ARCHIVE";

  const [demandes, setDemandes] = useState([]);
  const [archives, setArchives] = useState([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const pageSize = 5;

  const [showModal, setShowModal] = useState(false);

  const [archiveId, setArchiveId] = useState("");
  const [Description, setDescription] = useState("");
  const [dateRetourPrevue, setDateRetourPrevue] = useState("");

  const fetchDemandes = async (page = 0) => {
    const response = await getDemandes(page, pageSize);
    setDemandes(response.data.content || []);
    setTotalPages(response.data.totalPages || 0);
    setCurrentPage(response.data.number || 0);
  };

  const fetchArchives = async () => {
    const res = await getArchives(0, 1000);
    const list = res.data.content || [];
    setArchives(isEmployee ? list.filter((a) => a.disponible === true) : list);
  };

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      setError("");
      setSuccess("");
      try {
        await Promise.all([fetchDemandes(0), fetchArchives()]);
      } catch (err) {
        setError("Erreur lors du chargement des demandes");
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [role]);

  const handleOpenAdd = () => {
    setArchiveId("");
    setDescription("");
    setDateRetourPrevue("");
    setShowModal(true);
  };

  const handleSendDemande = async (e) => {
    e.preventDefault();

    if (!archiveId) {
      setError("Veuillez sélectionner une archive");
      return;
    }

    if (!Description || Description.trim().length < 5) {
      setError("Veuillez préciser la Description (min 5 caractères)");
      return;
    }

    try {
      await createDemande({
        archiveId: Number(archiveId),
        Description,
        dateRetourPrevue: dateRetourPrevue || null
      });

      setSuccess("Demande envoyée (EN_ATTENTE).");
      setShowModal(false);
      await fetchDemandes(0);

    } catch (err) {
      setError(err.response?.data || "Erreur lors de l'envoi");
    }
  };

  const handleValider = async (id) => {
    await validerDemande(id);
    setSuccess("Demande validée");
    fetchDemandes(currentPage);
    fetchArchives();
  };

  const handleRefuser = async (id) => {
    await refuserDemande(id);
    setSuccess("Demande refusée");
    fetchDemandes(currentPage);
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Supprimer cette demande ?")) return;
    await deleteDemande(id);
    fetchDemandes(currentPage);
  };

  const badge = (statut) => {
    if (statut === "VALIDEE") return "bg-success";
    if (statut === "REFUSEE") return "bg-danger";
    return "bg-warning text-dark";
  };

  return (
    <DashboardLayout>

      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold" style={{ color: "#2E7D32" }}>
          Gestion des demandes d'archives
        </h2>

        {isEmployee && (
          <button className="btn btn-success" onClick={handleOpenAdd}>
            Ajouter demande
          </button>
        )}
      </div>

      {loading && <div className="alert alert-info">Chargement...</div>}
      {error && <div className="alert alert-danger">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      {!loading && (
        <div className="card shadow-sm border-0">
          <div className="card-body">
            <table className="table table-hover align-middle">
              <thead className="table-light">
                <tr>
                  <th>ID</th>
                  <th>Archive</th>
                  <th>Description</th>
                  <th>Date demande</th>
                  <th>Retour prévu</th>
                  <th>Statut</th>
                  {canManage && <th>Actions</th>}
                </tr>
              </thead>

              <tbody>
                {demandes.length > 0 ? (
                  demandes.map((d) => (
                    <tr key={d.id}>
                      <td>{d.id}</td>
                      <td>{d.archiveId}</td>
                      <td>{d.Description || "—"}</td>
                      <td>{d.dateDemande?.split("T")[0] || "—"}</td>
                      <td>{d.dateRetourPrevue?.split("T")[0] || "—"}</td>
                      <td>
                        <span className={`badge ${badge(d.statut)}`}>
                          {d.statut}
                        </span>
                      </td>

                      {canManage && (
                        <td>
                          <div className="d-flex gap-2">
                            {d.statut === "EN_ATTENTE" && (
                              <>
                                <button
                                  className="btn btn-sm btn-success"
                                  onClick={() => handleValider(d.id)}
                                >
                                  Valider
                                </button>
                                <button
                                  className="btn btn-sm btn-secondary"
                                  onClick={() => handleRefuser(d.id)}
                                >
                                  Refuser
                                </button>
                              </>
                            )}
                          </div>
                        </td>
                      )}
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="7" className="text-center text-muted">
                      Aucune demande trouvée
                    </td>
                  </tr>
                )}
              </tbody>
            </table>

          </div>
        </div>
      )}

      {/* ✅ Modal création demande */}
      {showModal && isEmployee && (
        <>
          <div className="modal fade show d-block">
            <div className="modal-dialog">
              <div className="modal-content">

                <div className="modal-header">
                  <h5 className="modal-title">Envoyer une demande</h5>
                  <button className="btn-close" onClick={() => setShowModal(false)}></button>
                </div>

                <form onSubmit={handleSendDemande}>
                  <div className="modal-body">

                    <div className="mb-3">
                      <label className="form-label">Archive</label>
                      <select
                        className="form-select"
                        value={archiveId}
                        onChange={(e) => setArchiveId(e.target.value)}
                        required
                      >
                        <option value="">-- Sélectionner --</option>
                        {archives.map((a) => (
                          <option key={a.id} value={a.id}>
                            {a.reference} - {a.titre}
                          </option>
                        ))}
                      </select>
                    </div>

                    <div className="mb-3">
                      <label className="form-label">Description</label>
                      <textarea
                        className="form-control"
                        rows="3"
                        value={Description}
                        onChange={(e) => setDescription(e.target.value)}
                        placeholder="Expliquez la raison..."
                        required
                      />
                    </div>

                    <div className="mb-3">
                      <label className="form-label">Date retour prévue</label>
                      <input
                        type="date"
                        className="form-control"
                        value={dateRetourPrevue}
                        onChange={(e) => setDateRetourPrevue(e.target.value)}
                      />
                    </div>

                  </div>

                  <div className="modal-footer">
                    <button className="btn btn-secondary" onClick={() => setShowModal(false)}>
                      Fermer
                    </button>
                    <button type="submit" className="btn btn-primary">
                      Envoyer
                    </button>
                  </div>
                </form>

              </div>
            </div>
          </div>
          <div className="modal-backdrop fade show"></div>
        </>
      )}

    </DashboardLayout>
  );
};

export default DemandesPage;