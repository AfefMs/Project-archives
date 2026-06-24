import { useEffect, useState } from "react";
import DashboardLayout from "../components/DashboardLayout";
import { getMouvements } from "../api/mouvementApi";

const MouvementsPage = () => {
  const [mouvements, setMouvements] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const pageSize = 5;

  const fetchMouvements = async (page = currentPage) => {
    try {
      const response = await getMouvements(page, pageSize);
      setMouvements(response.data.content || []);
      setTotalPages(response.data.totalPages || 0);
      setCurrentPage(response.data.number || 0);
    } catch (err) {
      console.error(err);
      setError("Erreur lors du chargement des mouvements");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchMouvements(0);
  }, []);

  return (
    <DashboardLayout>
      <h2 className="fw-bold mb-4" style={{ color: "#2E7D32" }}>
        Gestion des mouvements
      </h2>

      {loading && <div className="alert alert-info">Chargement...</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      {!loading && (
        <div className="card shadow-sm border-0">
          <div className="card-body">
            <table className="table table-hover align-middle">
              <thead className="table-light">
                <tr>
                  <th>ID</th>
                  <th>Type</th>
                  <th>Date</th>
                  <th>Référence archive</th>
                  <th>Titre archive</th>
                  <th>Agent</th>
                </tr>
              </thead>
              <tbody>
                {mouvements.length > 0 ? (
                  mouvements.map((mouvement) => (
                    <tr key={mouvement.id}>
                      <td>{mouvement.id}</td>
                      <td>{mouvement.typeMouvement}</td>
                      <td>
                        {mouvement.dateMouvement
                          ? mouvement.dateMouvement.split("T")[0]
                          : "—"}
                      </td>
                      <td>{mouvement.archiveReference || "—"}</td>
                      <td>{mouvement.archiveTitre || "—"}</td>
                      <td>{mouvement.agentNom || "—"}</td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="6" className="text-center text-muted">
                      Aucun mouvement trouvé
                    </td>
                  </tr>
                )}
              </tbody>
            </table>

            <div className="d-flex justify-content-center align-items-center mt-3 gap-2">
              <button
                className="btn btn-outline-secondary btn-sm"
                disabled={currentPage === 0}
                onClick={() => fetchMouvements(currentPage - 1)}
              >
                Précédent
              </button>

              <span className="fw-semibold">
                {totalPages > 0
                  ? `Page ${currentPage + 1} / ${totalPages}`
                  : "Aucune page"}
              </span>

              <button
                className="btn btn-outline-secondary btn-sm"
                disabled={currentPage + 1 >= totalPages}
                onClick={() => fetchMouvements(currentPage + 1)}
              >
                Suivant
              </button>
            </div>
          </div>
        </div>
      )}
    </DashboardLayout>
  );
};

export default MouvementsPage;