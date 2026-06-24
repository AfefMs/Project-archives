import { useEffect, useState } from "react";
import DashboardLayout from "../components/DashboardLayout";
import { getUtilisateurs, createUtilisateur, updateUtilisateur } from "../api/utilisateurApi";
import { getRoles } from "../api/roleApi";

const UsersPage = () => {
  const [utilisateurs, setUtilisateurs] = useState([]);
  const [roles, setRoles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [showModal, setShowModal] = useState(false);
  const [editId, setEditId] = useState(null);

  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const pageSize = 5;

  const [formData, setFormData] = useState({
    nom: "",
    email: "",
    motDePasse: "",
    actif: true,
    roleId: "",
  });

  const fetchUtilisateurs = async (page = currentPage) => {
    try {
      const response = await getUtilisateurs(page, pageSize);
      setUtilisateurs(response.data.content || []);
      setTotalPages(response.data.totalPages || 0);
      setCurrentPage(response.data.number || 0);
    } catch (err) {
      console.error(err);
      setError("Erreur lors du chargement des utilisateurs");
    }
  };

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
      await Promise.all([fetchUtilisateurs(0), fetchRoles()]);
      setLoading(false);
    };
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const resetForm = () => {
    setFormData({
      nom: "",
      email: "",
      motDePasse: "",
      actif: true,
      roleId: "",
    });
    setEditId(null);
    setShowModal(false);
  };

  const handleEdit = (user) => {
    setFormData({
      nom: user.nom || "",
      email: user.email || "",
      motDePasse: "",
      actif: user.actif ?? true,
      roleId: user.roleId || "",
    });
    setEditId(user.id);
    setShowModal(true);
    setError("");
    setSuccess("");
  };

  const handleAdd = () => {
    setEditId(null);
    setFormData({
      nom: "",
      email: "",
      motDePasse: "",
      actif: true,
      roleId: "",
    });
    setShowModal(true);
    setError("");
    setSuccess("");
  };

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  // ✅ validation password
  const isPasswordValid = (pwd) => {
    if (!pwd) return false;
    const minLen = pwd.length >= 8;
    const hasSpecial = /[^a-zA-Z0-9]/.test(pwd);
    return minLen && hasSpecial;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      setError("");
      setSuccess("");

      // ✅ si création : mot de passe obligatoire et valide
      if (!editId) {
        if (!isPasswordValid(formData.motDePasse)) {
          setError("Mot de passe: au moins 8 caractères + 1 caractère spécial.");
          return;
        }
      }

      // ✅ si modification : si mot de passe rempli => doit être valide
      if (editId && formData.motDePasse?.trim()) {
        if (!isPasswordValid(formData.motDePasse.trim())) {
          setError("Mot de passe: au moins 8 caractères + 1 caractère spécial.");
          return;
        }
      }

      const payload = {
        nom: formData.nom,
        email: formData.email,
        actif: formData.actif,
        roleId: Number(formData.roleId),
        motDePasse: formData.motDePasse,
      };

      // ✅ en mode edit, si motDePasse vide => ne pas l'envoyer
      if (editId && (!payload.motDePasse || !payload.motDePasse.trim())) {
        delete payload.motDePasse;
      }

      if (editId) {
        await updateUtilisateur(editId, payload);
        setSuccess("Utilisateur modifié avec succès");
      } else {
        await createUtilisateur(payload);
        setSuccess("Utilisateur ajouté avec succès");
      }

      resetForm();
      fetchUtilisateurs(currentPage);
    } catch (err) {
      console.error(err);
      setError(
        err.response?.data ||
          (editId
            ? "Erreur lors de la modification de l'utilisateur"
            : "Erreur lors de l'ajout de l'utilisateur")
      );
      setSuccess("");
    }
  };

  const getRoleLabel = (roleId) => {
    const role = roles.find((r) => r.id === roleId);
    return role ? role.libelle : roleId;
  };

  return (
    <DashboardLayout>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold" style={{ color: "#2E7D32" }}>
          Gestion des utilisateurs
        </h2>

        <button className="btn btn-success" onClick={handleAdd}>
          Ajouter utilisateur
        </button>
      </div>

      {error && <div className="alert alert-danger">{String(error)}</div>}
      {success && <div className="alert alert-success">{success}</div>}
      {loading && <div className="alert alert-info">Chargement...</div>}

      {!loading && (
        <div className="card shadow-sm border-0">
          <div className="card-body">
            <table className="table table-hover align-middle">
              <thead className="table-light">
                <tr>
                  <th>ID</th>
                  <th>Nom</th>
                  <th>Email</th>
                  <th>Actif</th>
                  <th>Rôle</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {utilisateurs.length > 0 ? (
                  utilisateurs.map((user) => (
                    <tr key={user.id}>
                      <td>{user.id}</td>
                      <td>{user.nom}</td>
                      <td>{user.email}</td>
                      <td>
                        {user.actif ? (
                          <span className="badge bg-success">Oui</span>
                        ) : (
                          <span className="badge bg-danger">Non</span>
                        )}
                      </td>
                      <td>{getRoleLabel(user.roleId)}</td>
                      <td>
                        <button className="btn btn-sm btn-warning" onClick={() => handleEdit(user)}>
                          Modifier
                        </button>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="6" className="text-center text-muted">
                      Aucun utilisateur trouvé
                    </td>
                  </tr>
                )}
              </tbody>
            </table>

            <div className="d-flex justify-content-center align-items-center mt-3 gap-2">
              <button
                className="btn btn-outline-secondary btn-sm"
                disabled={currentPage === 0}
                onClick={() => fetchUtilisateurs(currentPage - 1)}
              >
                Précédent
              </button>

              <span className="fw-semibold">
                Page {currentPage + 1} / {totalPages}
              </span>

              <button
                className="btn btn-outline-secondary btn-sm"
                disabled={currentPage + 1 >= totalPages}
                onClick={() => fetchUtilisateurs(currentPage + 1)}
              >
                Suivant
              </button>
            </div>
          </div>
        </div>
      )}

      {showModal && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog modal-lg">
              <div className="modal-content">
                <div className="modal-header">
                  <h5 className="modal-title">
                    {editId ? "Modifier utilisateur" : "Ajouter utilisateur"}
                  </h5>
                  <button type="button" className="btn-close" onClick={resetForm}></button>
                </div>

                <form onSubmit={handleSubmit}>
                  <div className="modal-body">
                    <div className="row">
                      <div className="col-md-6 mb-3">
                        <label className="form-label">Nom</label>
                        <input
                          type="text"
                          className="form-control"
                          name="nom"
                          value={formData.nom}
                          onChange={handleChange}
                          required
                        />
                      </div>

                      <div className="col-md-6 mb-3">
                        <label className="form-label">Email</label>
                        <input
                          type="email"
                          className="form-control"
                          name="email"
                          value={formData.email}
                          onChange={handleChange}
                          required
                        />
                      </div>

                      <div className="col-md-6 mb-2">
                        <label className="form-label">
                          Mot de passe {editId && "(laisser vide si inchangé)"}
                        </label>
                        <input
                          type="password"
                          className="form-control"
                          name="motDePasse"
                          value={formData.motDePasse}
                          onChange={handleChange}
                          required={!editId}
                          minLength={8}
                          pattern="(?=.*[^a-zA-Z0-9]).{8,}"
                          title="Au moins 8 caractères et au moins 1 caractère spécial"
                        />
                        <small className="text-muted">
                          Règle: ≥ 8 caractères et ≥ 1 caractère spécial (ex: !@#).
                        </small>
                      </div>

                      <div className="col-md-6 mb-3">
                        <label className="form-label">Rôle</label>
                        <select
                          className="form-select"
                          name="roleId"
                          value={formData.roleId}
                          onChange={handleChange}
                          required
                        >
                          <option value="">-- Sélectionner un rôle --</option>
                          {roles.map((r) => (
                            <option key={r.id} value={r.id}>
                              {r.libelle}
                            </option>
                          ))}
                        </select>
                      </div>

                      <div className="col-md-6 mb-3 d-flex align-items-center">
                        <div className="form-check mt-4">
                          <input
                            className="form-check-input"
                            type="checkbox"
                            name="actif"
                            checked={formData.actif}
                            onChange={handleChange}
                            id="actifCheck"
                          />
                          <label className="form-check-label" htmlFor="actifCheck">
                            Actif
                          </label>
                        </div>
                      </div>
                    </div>
                  </div>

                  <div className="modal-footer">
                    <button type="button" className="btn btn-secondary" onClick={resetForm}>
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

export default UsersPage;