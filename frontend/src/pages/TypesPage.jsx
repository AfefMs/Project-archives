import { useEffect, useState } from "react";
import DashboardLayout from "../components/DashboardLayout";
import {
  getTypesArchives,
  createTypeArchive,
  updateTypeArchive,
} from "../api/typeArchiveApi";

const TypesPage = () => {
  const [types, setTypes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [showModal, setShowModal] = useState(false);
  const [editId, setEditId] = useState(null);

  const [formData, setFormData] = useState({
    libelle: "",
    description: "",
  });

  const fetchTypes = async () => {
    try {
      const response = await getTypesArchives();
      setTypes(response.data);
    } catch (err) {
      console.error(err);
      setError("Erreur lors du chargement des types d'archives");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchTypes();
  }, []);

  const resetForm = () => {
    setFormData({
      libelle: "",
      description: "",
    });
    setEditId(null);
    setShowModal(false);
  };

  const handleAdd = () => {
    setFormData({
      libelle: "",
      description: "",
    });
    setEditId(null);
    setShowModal(true);
    setError("");
    setSuccess("");
  };

  const handleEdit = (type) => {
    setFormData({
      libelle: type.libelle || "",
      description: type.description || "",
    });
    setEditId(type.id);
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
      if (editId) {
        await updateTypeArchive(editId, formData);
        setSuccess("Type d'archive modifié avec succès");
      } else {
        await createTypeArchive(formData);
        setSuccess("Type d'archive ajouté avec succès");
      }

      setError("");
      resetForm();
      fetchTypes();
    } catch (err) {
      console.error(err);
      setError(
        editId
          ? "Erreur lors de la modification du type d'archive"
          : "Erreur lors de l'ajout du type d'archive"
      );
      setSuccess("");
    }
  };

  return (
    <DashboardLayout>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold" style={{ color: "#2E7D32" }}>
          Gestion des types d'archives
        </h2>

        <button className="btn btn-success" onClick={handleAdd}>
          Ajouter type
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
                  <th>Description</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {types.length > 0 ? (
                  types.map((type) => (
                    <tr key={type.id}>
                      <td>{type.id}</td>
                      <td>{type.libelle}</td>
                      <td>{type.description}</td>
                      <td>
                        <button
                          className="btn btn-sm btn-warning"
                          onClick={() => handleEdit(type)}
                        >
                          Modifier
                        </button>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="4" className="text-center text-muted">
                      Aucun type d'archive trouvé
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
                  <h5 className="modal-title">
                    {editId
                      ? "Modifier type d'archive"
                      : "Ajouter type d'archive"}
                  </h5>
                  <button
                    type="button"
                    className="btn-close"
                    onClick={resetForm}
                  ></button>
                </div>

                <form onSubmit={handleSubmit}>
                  <div className="modal-body">
                    <div className="mb-3">
                      <label htmlFor="libelleType" className="form-label">
                        Libellé
                      </label>
                      <input
                        id="libelleType"
                        name="libelle"
                        type="text"
                        className="form-control"
                        value={formData.libelle}
                        onChange={handleChange}
                        required
                      />
                    </div>

                    <div className="mb-3">
                      <label htmlFor="descriptionType" className="form-label">
                        Description
                      </label>
                      <textarea
                        id="descriptionType"
                        name="description"
                        className="form-control"
                        value={formData.description}
                        onChange={handleChange}
                        rows="3"
                      ></textarea>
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
                      {editId ? "Mettre à jour" : "Enregistrer"}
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

export default TypesPage;