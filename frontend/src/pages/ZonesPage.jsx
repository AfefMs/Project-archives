import { useEffect, useState } from "react";
import DashboardLayout from "../components/DashboardLayout";
import { getZones, createZone } from "../api/zoneApi";

const ZonesPage = () => {
  const [zones, setZones] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [showModal, setShowModal] = useState(false);

  const [formData, setFormData] = useState({
    nom: "",
  });

  const fetchZones = async () => {
    try {
      const response = await getZones();
      setZones(response.data);
    } catch (err) {
      console.error(err);
      setError("Erreur lors du chargement des zones");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchZones();
  }, []);

  const resetForm = () => {
    setFormData({
      nom: "",
    });
    setShowModal(false);
  };

  const handleAdd = () => {
    setFormData({
      nom: "",
    });
    setShowModal(true);
    setError("");
    setSuccess("");
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      await createZone(formData);
      setSuccess("Zone ajoutée avec succès");
      setError("");
      resetForm();
      fetchZones();
    } catch (err) {
      console.error(err);
      setError("Erreur lors de l'ajout de la zone");
      setSuccess("");
    }
  };

  return (
    <DashboardLayout>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold" style={{ color: "#2E7D32" }}>
          Gestion des zones
        </h2>

        <button className="btn btn-success" onClick={handleAdd}>
          Ajouter zone
        </button>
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
                  <th>Nom de zone</th>
                </tr>
              </thead>
              <tbody>
                {zones.length > 0 ? (
                  zones.map((zone) => (
                    <tr key={zone.id}>
                      <td>{zone.id}</td>
                      <td>{zone.nom}</td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="2" className="text-center text-muted">
                      Aucune zone trouvée
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {showModal && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog">
              <div className="modal-content">
                <div className="modal-header">
                  <h5 className="modal-title">Ajouter zone</h5>
                  <button
                    type="button"
                    className="btn-close"
                    onClick={resetForm}
                  ></button>
                </div>

                <form onSubmit={handleSubmit}>
                  <div className="modal-body">
                    <div className="mb-3">
                      <label htmlFor="nom" className="form-label">
                        Nom de zone
                      </label>
                      <input
                        id="nom"
                        name="nom"
                        type="text"
                        className="form-control"
                        value={formData.nom}
                        onChange={handleChange}
                        required
                      />
                    </div>
                  </div>

                  <div className="modal-footer">
                    <button
                      type="button"
                      className="btn btn-secondary"
                      onClick={resetForm}
                    >
                      Fermer
                    </button>
                    <button type="submit" className="btn btn-primary">
                      Enregistrer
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

export default ZonesPage;