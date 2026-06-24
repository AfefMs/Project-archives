import { useEffect, useState } from "react";
import DashboardLayout from "../components/DashboardLayout";
import {
  getEmplacements,
  createEmplacement,
  deleteEmplacement,
} from "../api/emplacementApi";
import { getZones } from "../api/zoneApi";

const EmplacementsPage = () => {
  const [emplacements, setEmplacements] = useState([]);
  const [zones, setZones] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [showModal, setShowModal] = useState(false);

  const [formData, setFormData] = useState({
    code: "",
    zoneId: "",
  });

  const fetchEmplacements = async () => {
    try {
      const response = await getEmplacements();
      setEmplacements(response.data);
    } catch (err) {
      console.error(err);
      setError("Erreur lors du chargement des emplacements");
    }
  };

  const fetchZones = async () => {
    try {
      const response = await getZones();
      setZones(response.data);
    } catch (err) {
      console.error(err);
      setError("Erreur lors du chargement des zones");
    }
  };

  useEffect(() => {
    const loadData = async () => {
      setLoading(true);
      await Promise.all([fetchEmplacements(), fetchZones()]);
      setLoading(false);
    };

    loadData();
  }, []);

  const resetForm = () => {
    setFormData({
      code: "",
      zoneId: "",
    });
    setShowModal(false);
  };

  const handleAdd = () => {
    setFormData({
      code: "",
      zoneId: "",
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
      const payload = {
        code: formData.code,
        zone: {
          id: Number(formData.zoneId),
        },
      };

      await createEmplacement(payload);

      setSuccess("Emplacement ajouté avec succès");
      setError("");
      resetForm();
      fetchEmplacements();
    } catch (err) {
      console.error(err);
      setError("Erreur lors de l'ajout de l'emplacement");
      setSuccess("");
    }
  };

  const handleDelete = async (id) => {
    const confirmDelete = window.confirm(
      "Voulez-vous vraiment supprimer cet emplacement ?"
    );

    if (!confirmDelete) return;

    try {
      await deleteEmplacement(id);
      setSuccess("Emplacement supprimé avec succès");
      setError("");
      fetchEmplacements();
    } catch (err) {
      console.error(err);
      setError("Erreur lors de la suppression de l'emplacement");
      setSuccess("");
    }
  };

  return (
    <DashboardLayout>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold" style={{ color: "#2E7D32" }}>
          Gestion des emplacements
        </h2>

        <button className="btn btn-success" onClick={handleAdd}>
          Ajouter emplacement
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
                  <th>Code</th>
                  <th>Zone</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {emplacements.length > 0 ? (
                  emplacements.map((emplacement) => (
                    <tr key={emplacement.id}>
                      <td>{emplacement.id}</td>
                      <td>{emplacement.code}</td>
                      <td>{emplacement.zone?.nom || "—"}</td>
                      <td>
                        <button
                          className="btn btn-sm btn-danger"
                          onClick={() => handleDelete(emplacement.id)}
                        >
                          Supprimer
                        </button>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="4" className="text-center text-muted">
                      Aucun emplacement trouvé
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
                  <h5 className="modal-title">Ajouter emplacement</h5>
                  <button
                    type="button"
                    className="btn-close"
                    onClick={resetForm}
                  ></button>
                </div>

                <form onSubmit={handleSubmit}>
                  <div className="modal-body">
                    <div className="mb-3">
                      <label className="form-label">Code</label>
                      <input
                        type="text"
                        className="form-control"
                        name="code"
                        value={formData.code}
                        onChange={handleChange}
                        required
                      />
                    </div>

                    <div className="mb-3">
                      <label className="form-label">Zone</label>
                      <select
                        className="form-select"
                        name="zoneId"
                        value={formData.zoneId}
                        onChange={handleChange}
                        required
                      >
                        <option value="">-- Sélectionner une zone --</option>
                        {zones.map((zone) => (
                          <option key={zone.id} value={zone.id}>
                            {zone.nom}
                          </option>
                        ))}
                      </select>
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

export default EmplacementsPage;