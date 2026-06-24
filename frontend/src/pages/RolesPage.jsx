import { useEffect, useState } from "react";
import DashboardLayout from "../components/DashboardLayout";
import { getRoles, createRole, deleteRole } from "../api/roleApi";

const RolesPage = () => {
  const [roles, setRoles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [showModal, setShowModal] = useState(false);

  const [formData, setFormData] = useState({
    libelle: "",
  });

  const fetchRoles = async () => {
    try {
      const response = await getRoles();
      setRoles(response.data || []);
    } catch (err) {
      console.error(err);
      setError("Erreur lors du chargement des rôles");
    }
  };

  useEffect(() => {
    const loadData = async () => {
      setLoading(true);
      await fetchRoles();
      setLoading(false);
    };

    loadData();
  }, []);

  const resetForm = () => {
    setFormData({
      libelle: "",
    });
    setShowModal(false);
  };

  const handleAdd = () => {
    setFormData({
      libelle: "",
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
        libelle: formData.libelle.trim().toUpperCase(),
      };

      await createRole(payload);
      setSuccess("Rôle ajouté avec succès");
      setError("");
      resetForm();
      fetchRoles();
    } catch (err) {
      console.error(err);
      setError("Erreur lors de l'ajout du rôle");
      setSuccess("");
    }
  };

  const handleDelete = async (id) => {
    const confirmDelete = window.confirm(
      "Voulez-vous vraiment supprimer ce rôle ?"
    );

    if (!confirmDelete) return;

    try {
      await deleteRole(id);
      setSuccess("Rôle supprimé avec succès");
      setError("");
      fetchRoles();
    } catch (err) {
      console.error(err);
      setError("Erreur lors de la suppression du rôle");
      setSuccess("");
    }
  };

  return (
    <DashboardLayout>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold" style={{ color: "#2E7D32" }}>
          Gestion des rôles
        </h2>

        <button className="btn btn-success" onClick={handleAdd}>
          Ajouter rôle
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
                  <th>Libellé</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {roles.length > 0 ? (
                  roles.map((role) => (
                    <tr key={role.id}>
                      <td>{role.id}</td>
                      <td>
                        <span className="badge bg-success">{role.libelle}</span>
                      </td>
                      <td>
                        <button
                          className="btn btn-sm btn-danger"
                          onClick={() => handleDelete(role.id)}
                        >
                          Supprimer
                        </button>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="3" className="text-center text-muted">
                      Aucun rôle trouvé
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
                  <h5 className="modal-title">Ajouter rôle</h5>
                  <button
                    type="button"
                    className="btn-close"
                    onClick={resetForm}
                  ></button>
                </div>

                <form onSubmit={handleSubmit}>
                  <div className="modal-body">
                    <div className="mb-3">
                      <label className="form-label">Libellé</label>
                      <input
                        type="text"
                        className="form-control"
                        name="libelle"
                        value={formData.libelle}
                        onChange={handleChange}
                        placeholder="Ex: ADMIN, AGENT_ARCHIVE, EMPLOYE"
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

export default RolesPage;