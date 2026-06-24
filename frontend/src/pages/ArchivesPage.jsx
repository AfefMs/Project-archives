import { useEffect, useState } from "react";
import DashboardLayout from "../components/DashboardLayout";
import {
  getArchives,
  createArchive,
  deleteArchive,
  retournerArchive,
} from "../api/archiveApi";
import { getTypesArchives } from "../api/typeArchiveApi";
import { getZones } from "../api/zoneApi";
import { getEmplacements } from "../api/emplacementApi";
import {
  getDocumentsByArchive,
  uploadMultipleDocuments,
  deleteDocument,
  downloadDocument,
} from "../api/documentArchiveApi";

const PAGE_SIZE = 5;

const ArchivesPage = () => {
  const role = localStorage.getItem("role") || "EMPLOYE";

  const [allArchives, setAllArchives] = useState([]);
  const [archives, setArchives] = useState([]);
  const [types, setTypes] = useState([]);
  const [zones, setZones] = useState([]);
  const [emplacements, setEmplacements] = useState([]);

  const [loading, setLoading] = useState(true);
  const [documentsLoading, setDocumentsLoading] = useState(false);
  const [saving, setSaving] = useState(false);

  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const [searchQ, setSearchQ] = useState("");
  const [filterTypeId, setFilterTypeId] = useState("");
  const [filterZoneId, setFilterZoneId] = useState("");

  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const [showAddModal, setShowAddModal] = useState(false);
  const [showDetailsModal, setShowDetailsModal] = useState(false);
  const [showUploadModal, setShowUploadModal] = useState(false);
  const [showDocumentsModal, setShowDocumentsModal] = useState(false);
  const [showPreviewModal, setShowPreviewModal] = useState(false);

  const [selectedArchive, setSelectedArchive] = useState(null);
  const [archiveDocuments, setArchiveDocuments] = useState([]);
  const [selectedFiles, setSelectedFiles] = useState([]); // upload modal

  // fichiers choisis dans le popup "Ajouter archive"
  const [addFiles, setAddFiles] = useState([]);

  const [previewDoc, setPreviewDoc] = useState(null);
  const [previewUrl, setPreviewUrl] = useState("");
  const [previewText, setPreviewText] = useState("");
  const [previewMode, setPreviewMode] = useState("");

  const [formData, setFormData] = useState({
    reference: "",
    titre: "",
    description: "",
    typeArchiveId: "",
    zoneId: "",
    emplacementId: "",
    disponible: true,
  });

  const normalize = (value) => (value || "").toString().trim().toLowerCase();

  const getFileExtension = (name = "") => {
    const parts = name.split(".");
    return parts.length > 1 ? parts.pop().toLowerCase() : "";
  };

  const detectPreviewMode = (doc, mime = "") => {
    const ext = getFileExtension(doc?.nomFichier);

    if (
      mime.startsWith("image/") ||
      ["png", "jpg", "jpeg", "gif", "webp", "bmp", "svg"].includes(ext)
    ) {
      return "image";
    }

    if (mime === "application/pdf" || ext === "pdf") {
      return "pdf";
    }

    if (
      mime.startsWith("text/") ||
      mime.includes("json") ||
      mime.includes("xml") ||
      ["txt", "csv", "md", "log", "json", "xml"].includes(ext)
    ) {
      return "text";
    }

    return "other";
  };

  const getTypeLabel = (id) => {
    const t = types.find((type) => Number(type.id) === Number(id));
    return t ? t.libelle : "—";
  };

  const getZoneLabel = (archive) => {
    const empl = emplacements.find(
      (e) => Number(e.id) === Number(archive.emplacementId)
    );
    return empl?.zone?.nom || "—";
  };

  const getEmplacementLabel = (archive) => {
    const empl = emplacements.find(
      (e) => Number(e.id) === Number(archive.emplacementId)
    );
    return empl ? empl.code : "—";
  };

  const refreshDisplayedArchives = (
    page = 0,
    sourceArchives = allArchives,
    sourceEmplacements = emplacements,
    q = searchQ,
    typeId = filterTypeId,
    zoneId = filterZoneId
  ) => {
    let filtered = [...sourceArchives];

    const query = normalize(q);

    // recherche par titre + reference + description (même si pas affichés dans table)
    if (query) {
      filtered = filtered.filter(
        (a) =>
          normalize(a.titre).includes(query) ||
          normalize(a.reference).includes(query) ||
          normalize(a.description).includes(query)
      );
    }

    if (typeId) {
      filtered = filtered.filter(
        (a) => String(a.typeArchiveId) === String(typeId)
      );
    }

    if (zoneId) {
      const emplacementIdsInZone = sourceEmplacements
        .filter((e) => String(e.zone?.id) === String(zoneId))
        .map((e) => e.id);

      filtered = filtered.filter((a) =>
        emplacementIdsInZone.includes(a.emplacementId)
      );
    }

    const pages = Math.ceil(filtered.length / PAGE_SIZE);
    const safePage = pages === 0 ? 0 : Math.min(page, pages - 1);
    const start = safePage * PAGE_SIZE;

    setTotalPages(pages);
    setCurrentPage(safePage);
    setArchives(filtered.slice(start, start + PAGE_SIZE));
  };

  const loadData = async () => {
    try {
      setLoading(true);
      setError("");

      const [archivesRes, typesRes, zonesRes, emplacementsRes] =
        await Promise.all([
          getArchives(0, 1000),
          getTypesArchives(),
          getZones(),
          getEmplacements(),
        ]);

      const loadedArchives = archivesRes.data.content || [];
      const loadedTypes = typesRes.data || [];
      const loadedZones = zonesRes.data || [];
      const loadedEmplacements = emplacementsRes.data || [];

      setAllArchives(loadedArchives);
      setTypes(loadedTypes);
      setZones(loadedZones);
      setEmplacements(loadedEmplacements);

      refreshDisplayedArchives(
        0,
        loadedArchives,
        loadedEmplacements,
        searchQ,
        filterTypeId,
        filterZoneId
      );
    } catch (err) {
      console.error(err);
      setError("Erreur lors du chargement des archives");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const availableEmplacements = formData.zoneId
    ? emplacements.filter((e) => String(e.zone?.id) === String(formData.zoneId))
    : [];

  const resetAddForm = () => {
    setFormData({
      reference: "",
      titre: "",
      description: "",
      typeArchiveId: "",
      zoneId: "",
      emplacementId: "",
      disponible: true,
    });
    setAddFiles([]);
    setShowAddModal(false);
  };

  const handleAddArchive = () => {
    setFormData({
      reference: "",
      titre: "",
      description: "",
      typeArchiveId: "",
      zoneId: "",
      emplacementId: "",
      disponible: true,
    });
    setAddFiles([]);
    setError("");
    setSuccess("");
    setShowAddModal(true);
  };

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;

    setFormData((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  const handleZoneChange = (e) => {
    const { value } = e.target;

    setFormData((prev) => ({
      ...prev,
      zoneId: value,
      emplacementId: "",
    }));
  };

  const handleAddFilesChange = (e) => {
    setAddFiles(Array.from(e.target.files || []));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!formData.reference.trim()) return setError("La référence est obligatoire");
    if (!formData.titre.trim()) return setError("Le titre est obligatoire");
    if (!formData.typeArchiveId) return setError("Veuillez sélectionner un type d'archive");
    if (!formData.zoneId) return setError("Veuillez sélectionner une zone");
    if (!formData.emplacementId) return setError("Veuillez sélectionner un emplacement");

    try {
      setSaving(true);
      setError("");
      setSuccess("");

      const payload = {
        reference: formData.reference.trim(),
        titre: formData.titre.trim(),
        description: formData.description.trim(),
        disponible: formData.disponible,
        typeArchiveId: Number(formData.typeArchiveId),
        emplacementId: Number(formData.emplacementId),
      };

      const response = await createArchive(payload);
      const createdArchive = response?.data;

      if (createdArchive?.id && addFiles.length > 0) {
        await uploadMultipleDocuments(createdArchive.id, addFiles);
      }

      setSuccess(
        addFiles.length > 0
          ? "Archive + documents ajoutés avec succès"
          : "Archive ajoutée avec succès"
      );

      setShowAddModal(false);
      setAddFiles([]);
      await loadData();
    } catch (err) {
      console.error(err);
      setError(err.response?.data || "Erreur lors de l'ajout de l'archive");
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Supprimer cette archive ?")) return;

    try {
      await deleteArchive(id);
      setSuccess("Archive supprimée avec succès");
      setError("");
      await loadData();
    } catch (err) {
      console.error(err);
      setError("Erreur lors de la suppression de l'archive");
    }
  };

  const handleRetour = async (id) => {
    try {
      await retournerArchive(id);
      setSuccess("Archive retournée avec succès");
      setError("");
      await loadData();
    } catch (err) {
      console.error(err);
      setError("Erreur lors du retour de l'archive");
    }
  };

  const openDetails = (archive) => {
    setSelectedArchive(archive);
    setShowDetailsModal(true);
    setError("");
  };

  const openDocuments = async (archive) => {
    setSelectedArchive(archive);
    setShowDocumentsModal(true);
    setDocumentsLoading(true);
    setArchiveDocuments([]);

    try {
      const response = await getDocumentsByArchive(archive.id);
      setArchiveDocuments(response.data || []);
    } catch (err) {
      console.error(err);
      setError("Erreur lors du chargement des documents");
    } finally {
      setDocumentsLoading(false);
    }
  };

  const openUploadModal = (archive) => {
    setSelectedArchive(archive);
    setSelectedFiles([]);
    setShowUploadModal(true);
    setError("");
    setSuccess("");
  };

  const handleFileChange = (e) => {
    setSelectedFiles(Array.from(e.target.files || []));
  };

  const handleUploadSubmit = async (e) => {
    e.preventDefault();

    if (!selectedArchive) return;

    if (!selectedFiles.length) {
      setError("Veuillez sélectionner au moins un fichier");
      return;
    }

    try {
      setSaving(true);
      setError("");

      await uploadMultipleDocuments(selectedArchive.id, selectedFiles);

      setSuccess("Documents uploadés avec succès");
      setShowUploadModal(false);
      setSelectedFiles([]);

      const response = await getDocumentsByArchive(selectedArchive.id);
      setArchiveDocuments(response.data || []);
      setShowDocumentsModal(true);
    } catch (err) {
      console.error(err);
      setError("Erreur lors de l'upload des documents");
    } finally {
      setSaving(false);
    }
  };

  const handleDeleteDocument = async (documentId) => {
    if (!window.confirm("Supprimer ce document ?")) return;

    try {
      await deleteDocument(documentId);

      if (selectedArchive) {
        const response = await getDocumentsByArchive(selectedArchive.id);
        setArchiveDocuments(response.data || []);
      }

      setSuccess("Document supprimé avec succès");
      setError("");
    } catch (err) {
      console.error(err);
      setError("Erreur lors de la suppression du document");
    }
  };

  const closePreviewModal = () => {
    if (previewUrl) window.URL.revokeObjectURL(previewUrl);

    setShowPreviewModal(false);
    setPreviewDoc(null);
    setPreviewUrl("");
    setPreviewText("");
    setPreviewMode("");
  };

  const handleViewDocument = async (doc) => {
    try {
      const response = await downloadDocument(doc.id);
      const blob = response.data;

      const mime =
        blob?.type ||
        response?.headers?.["content-type"] ||
        doc.typeFichier ||
        "";

      const mode = detectPreviewMode(doc, mime);

      setPreviewDoc(doc);
      setPreviewMode(mode);

      if (mode === "text") {
        const text = await blob.text();
        setPreviewText(text);
        setPreviewUrl("");
      } else {
        const typedBlob = new Blob([blob], { type: mime || "application/octet-stream" });
        const url = window.URL.createObjectURL(typedBlob);
        setPreviewUrl(url);
        setPreviewText("");
      }

      setShowPreviewModal(true);
    } catch (err) {
      console.error(err);
      setError("Erreur lors de l'ouverture du document");
    }
  };

  return (
    <DashboardLayout>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold" style={{ color: "#2E7D32" }}>
          Gestion des archives
        </h2>

        {(role === "ADMIN" || role === "AGENT_ARCHIVE") && (
          <button className="btn btn-success" onClick={handleAddArchive}>
            Ajouter archive
          </button>
        )}
      </div>

      {error && <div className="alert alert-danger">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}
      {loading && <div className="alert alert-info">Chargement...</div>}

      {/* Filtres */}
      <div className="card shadow-sm mb-4">
        <div className="card-body">
          <div className="row g-3">
            <div className="col-md-4">
              <input
                className="form-control"
                placeholder="Titre (ou mot-clé)"
                value={searchQ}
                onChange={(e) => setSearchQ(e.target.value)}
              />
            </div>

            <div className="col-md-3">
              <select
                className="form-select"
                value={filterTypeId}
                onChange={(e) => setFilterTypeId(e.target.value)}
              >
                <option value="">Tous les types</option>
                {types.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.libelle}
                  </option>
                ))}
              </select>
            </div>

            <div className="col-md-3">
              <select
                className="form-select"
                value={filterZoneId}
                onChange={(e) => setFilterZoneId(e.target.value)}
              >
                <option value="">Toutes les zones</option>
                {zones.map((z) => (
                  <option key={z.id} value={z.id}>
                    {z.nom}
                  </option>
                ))}
              </select>
            </div>

            <div className="col-md-2">
              <button
                className="btn btn-success w-100"
                onClick={() => refreshDisplayedArchives(0, allArchives, emplacements)}
              >
                Rechercher
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* Table (sans référence + sans description) */}
      <div className="card shadow-sm">
        <div className="card-body">
          <table className="table table-hover align-middle">
            <thead className="table-light">
              <tr>
                <th>ID</th>
                <th>Titre</th>
                <th>Type</th>
                <th>Zone</th>
                <th>Code-barres</th>
                <th>Disponible</th>
                <th style={{ minWidth: "520px" }}>Actions</th>
              </tr>
            </thead>

            <tbody>
              {!loading && archives.length > 0 ? (
                archives.map((a) => (
                  <tr key={a.id}>
                    <td>{a.id}</td>

                    {/* ✅ titre cliquable */}
                    <td
                      style={{ cursor: "pointer", color: "#2E7D32", fontWeight: 600 }}
                      title="Cliquer pour voir détail"
                      onClick={() => openDetails(a)}
                    >
                      {a.titre}
                    </td>

                    <td>{getTypeLabel(a.typeArchiveId)}</td>
                    <td>{getZoneLabel(a)}</td>
                    <td>
                      <span className="badge bg-secondary">
                        {a.codeBarreValeur || "—"}
                      </span>
                    </td>
                    <td>
                      {a.disponible ? (
                        <span className="badge bg-success">Oui</span>
                      ) : (
                        <span className="badge bg-danger">Non</span>
                      )}
                    </td>

                    <td>
                      <div
                        className="d-flex align-items-center gap-2"
                        style={{ flexWrap: "nowrap", whiteSpace: "nowrap" }}
                      >
                        <button
                          className="btn btn-sm btn-secondary"
                          onClick={() => openDetails(a)}
                        >
                          Voir détail
                        </button>

                        {(role === "ADMIN" || role === "AGENT_ARCHIVE") && (
                          <button
                            className="btn btn-sm btn-primary"
                            onClick={() => openUploadModal(a)}
                          >
                            Upload docs
                          </button>
                        )}

                        <button
                          className="btn btn-sm btn-info text-white"
                          onClick={() => openDocuments(a)}
                        >
                          Voir docs
                        </button>

                        {!a.disponible && (
                          <button
                            className="btn btn-sm btn-outline-primary"
                            onClick={() => handleRetour(a.id)}
                          >
                            Retour
                          </button>
                        )}

                        {role === "ADMIN" && (
                          <button
                            className="btn btn-sm btn-danger"
                            onClick={() => handleDelete(a.id)}
                          >
                            Supprimer
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))
              ) : (
                !loading && (
                  <tr>
                    <td colSpan="7" className="text-center text-muted">
                      Aucune archive trouvée
                    </td>
                  </tr>
                )
              )}
            </tbody>
          </table>

          {/* Pagination */}
          <div className="d-flex justify-content-between mt-3 align-items-center">
            <button
              className="btn btn-outline-secondary"
              disabled={currentPage === 0}
              onClick={() => refreshDisplayedArchives(currentPage - 1)}
            >
              Précédent
            </button>

            <span>
              {totalPages > 0 ? `Page ${currentPage + 1} / ${totalPages}` : "Aucune page"}
            </span>

            <button
              className="btn btn-outline-secondary"
              disabled={currentPage + 1 >= totalPages}
              onClick={() => refreshDisplayedArchives(currentPage + 1)}
            >
              Suivant
            </button>
          </div>
        </div>
      </div>

      {/* Modal Ajout archive (inchangé, inclut upload optionnel) */}
      {showAddModal && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog modal-lg">
              <div className="modal-content">
                <div className="modal-header">
                  <h5 className="modal-title">Ajouter archive</h5>
                  <button type="button" className="btn-close" onClick={resetAddForm}></button>
                </div>

                <form onSubmit={handleSubmit}>
                  <div className="modal-body">
                    <div className="row">
                      <div className="col-md-6 mb-3">
                        <label className="form-label">Référence</label>
                        <input
                          type="text"
                          className="form-control"
                          name="reference"
                          value={formData.reference}
                          onChange={handleChange}
                          required
                        />
                      </div>

                      <div className="col-md-6 mb-3">
                        <label className="form-label">Titre</label>
                        <input
                          type="text"
                          className="form-control"
                          name="titre"
                          value={formData.titre}
                          onChange={handleChange}
                          required
                        />
                      </div>

                      <div className="col-md-12 mb-3">
                        <label className="form-label">Description</label>
                        <textarea
                          className="form-control"
                          name="description"
                          value={formData.description}
                          onChange={handleChange}
                          rows="3"
                        />
                      </div>

                      <div className="col-md-6 mb-3">
                        <label className="form-label">Type</label>
                        <select
                          className="form-select"
                          name="typeArchiveId"
                          value={formData.typeArchiveId}
                          onChange={handleChange}
                          required
                        >
                          <option value="">-- Sélectionner un type --</option>
                          {types.map((t) => (
                            <option key={t.id} value={t.id}>
                              {t.libelle}
                            </option>
                          ))}
                        </select>
                      </div>

                      <div className="col-md-6 mb-3">
                        <label className="form-label">Zone</label>
                        <select
                          className="form-select"
                          name="zoneId"
                          value={formData.zoneId}
                          onChange={handleZoneChange}
                          required
                        >
                          <option value="">-- Sélectionner une zone --</option>
                          {zones.map((z) => (
                            <option key={z.id} value={z.id}>
                              {z.nom}
                            </option>
                          ))}
                        </select>
                      </div>

                      <div className="col-md-6 mb-3">
                        <label className="form-label">Emplacement</label>
                        <select
                          className="form-select"
                          name="emplacementId"
                          value={formData.emplacementId}
                          onChange={handleChange}
                          required
                          disabled={!formData.zoneId}
                        >
                          <option value="">-- Sélectionner un emplacement --</option>
                          {availableEmplacements.map((e) => (
                            <option key={e.id} value={e.id}>
                              {e.code} {e.zone?.nom ? `(${e.zone.nom})` : ""}
                            </option>
                          ))}
                        </select>
                      </div>

                      <div className="col-md-6 mb-3 d-flex align-items-center">
                        <div className="form-check mt-4">
                          <input
                            className="form-check-input"
                            type="checkbox"
                            name="disponible"
                            checked={formData.disponible}
                            onChange={handleChange}
                            id="disponibleCheck"
                          />
                          <label className="form-check-label" htmlFor="disponibleCheck">
                            Disponible
                          </label>
                        </div>
                      </div>

                      {(role === "ADMIN" || role === "AGENT_ARCHIVE") && (
                        <div className="col-md-12 mb-3">
                          <label className="form-label">Documents (optionnels)</label>
                          <input
                            type="file"
                            className="form-control"
                            multiple
                            onChange={handleAddFilesChange}
                            accept=".pdf,.png,.jpg,.jpeg,.gif,.txt,.csv,.json,.xml,.webp"
                          />
                          {addFiles.length > 0 && (
                            <div className="mt-2">
                              <small className="text-muted">
                                {addFiles.length} fichier(s) sélectionné(s)
                              </small>
                            </div>
                          )}
                        </div>
                      )}
                    </div>
                  </div>

                  <div className="modal-footer">
                    <button type="button" className="btn btn-secondary" onClick={resetAddForm}>
                      Fermer
                    </button>
                    <button type="submit" className="btn btn-primary" disabled={saving}>
                      {saving ? "Enregistrement..." : "Enregistrer"}
                    </button>
                  </div>
                </form>
              </div>
            </div>
          </div>

          <div className="modal-backdrop fade show"></div>
        </>
      )}

      {/* Modal Détails archive */}
      {showDetailsModal && selectedArchive && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog modal-lg">
              <div className="modal-content">
                <div className="modal-header">
                  <h5 className="modal-title">Détails de l'archive</h5>
                  <button
                    type="button"
                    className="btn-close"
                    onClick={() => {
                      setShowDetailsModal(false);
                      setSelectedArchive(null);
                    }}
                  ></button>
                </div>

                <div className="modal-body">
                  <div className="row">
                    <div className="col-md-6 mb-2">
                      <strong>ID :</strong> {selectedArchive.id}
                    </div>
                    <div className="col-md-6 mb-2">
                      <strong>Référence :</strong> {selectedArchive.reference}
                    </div>
                    <div className="col-md-6 mb-2">
                      <strong>Titre :</strong> {selectedArchive.titre}
                    </div>
                    <div className="col-md-6 mb-2">
                      <strong>Type :</strong> {getTypeLabel(selectedArchive.typeArchiveId)}
                    </div>
                    <div className="col-md-6 mb-2">
                      <strong>Zone :</strong> {getZoneLabel(selectedArchive)}
                    </div>
                    <div className="col-md-6 mb-2">
                      <strong>Emplacement :</strong> {getEmplacementLabel(selectedArchive)}
                    </div>
                    <div className="col-md-12 mb-2">
                      <strong>Description :</strong> {selectedArchive.description || "—"}
                    </div>
                    <div className="col-md-6 mb-2">
                      <strong>Code-barres :</strong>{" "}
                      <span className="badge bg-secondary">
                        {selectedArchive.codeBarreValeur || "—"}
                      </span>
                    </div>
                    <div className="col-md-6 mb-2">
                      <strong>Disponible :</strong>{" "}
                      {selectedArchive.disponible ? (
                        <span className="badge bg-success">Oui</span>
                      ) : (
                        <span className="badge bg-danger">Non</span>
                      )}
                    </div>
                  </div>
                </div>

                <div className="modal-footer">
                  <button
                    className="btn btn-outline-info"
                    onClick={() => {
                      setShowDetailsModal(false);
                      openDocuments(selectedArchive);
                    }}
                  >
                    Voir docs
                  </button>

                  {(role === "ADMIN" || role === "AGENT_ARCHIVE") && (
                    <button
                      className="btn btn-primary"
                      onClick={() => {
                        setShowDetailsModal(false);
                        openUploadModal(selectedArchive);
                      }}
                    >
                      Upload docs
                    </button>
                  )}

                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={() => {
                      setShowDetailsModal(false);
                      setSelectedArchive(null);
                    }}
                  >
                    Fermer
                  </button>
                </div>
              </div>
            </div>
          </div>

          <div className="modal-backdrop fade show"></div>
        </>
      )}

      {/* Modal Upload docs */}
      {showUploadModal && selectedArchive && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog">
              <div className="modal-content">
                <div className="modal-header">
                  <h5 className="modal-title">Upload documents - {selectedArchive.titre}</h5>
                  <button
                    type="button"
                    className="btn-close"
                    onClick={() => {
                      setShowUploadModal(false);
                      setSelectedArchive(null);
                      setSelectedFiles([]);
                    }}
                  ></button>
                </div>

                <form onSubmit={handleUploadSubmit}>
                  <div className="modal-body">
                    <label className="form-label">Sélectionner les fichiers</label>
                    <input
                      type="file"
                      className="form-control"
                      multiple
                      onChange={handleFileChange}
                      accept=".pdf,.png,.jpg,.jpeg,.gif,.txt,.csv,.json,.xml,.webp"
                    />

                    {selectedFiles.length > 0 && (
                      <div className="mt-3">
                        <strong>Fichiers sélectionnés :</strong>
                        <ul className="mb-0">
                          {selectedFiles.map((file, index) => (
                            <li key={index}>{file.name}</li>
                          ))}
                        </ul>
                      </div>
                    )}
                  </div>

                  <div className="modal-footer">
                    <button
                      type="button"
                      className="btn btn-secondary"
                      onClick={() => {
                        setShowUploadModal(false);
                        setSelectedArchive(null);
                        setSelectedFiles([]);
                      }}
                    >
                      Fermer
                    </button>
                    <button type="submit" className="btn btn-primary" disabled={saving}>
                      {saving ? "Upload..." : "Uploader"}
                    </button>
                  </div>
                </form>
              </div>
            </div>
          </div>

          <div className="modal-backdrop fade show"></div>
        </>
      )}

      {/* Modal Voir docs */}
      {showDocumentsModal && selectedArchive && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog modal-xl">
              <div className="modal-content">
                <div className="modal-header">
                  <h5 className="modal-title">Documents de l'archive - {selectedArchive.titre}</h5>
                  <button
                    type="button"
                    className="btn-close"
                    onClick={() => {
                      setShowDocumentsModal(false);
                      setSelectedArchive(null);
                      setArchiveDocuments([]);
                    }}
                  ></button>
                </div>

                <div className="modal-body">
                  {documentsLoading ? (
                    <div className="alert alert-info">Chargement...</div>
                  ) : archiveDocuments.length > 0 ? (
                    <table className="table table-hover align-middle">
                      <thead className="table-light">
                        <tr>
                          <th>ID</th>
                          <th>Nom fichier</th>
                          <th>Type</th>
                          <th>Taille</th>
                          <th style={{ minWidth: "180px" }}>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {archiveDocuments.map((doc) => (
                          <tr key={doc.id}>
                            <td>{doc.id}</td>
                            <td>{doc.nomFichier}</td>
                            <td>{doc.typeFichier || "—"}</td>
                            <td>
                              {doc.taille ? `${Math.round(doc.taille / 1024)} Ko` : "—"}
                            </td>
                            <td>
                              <div className="d-flex gap-2" style={{ flexWrap: "nowrap" }}>
                                <button
                                  className="btn btn-sm btn-info text-white"
                                  onClick={() => handleViewDocument(doc)}
                                >
                                  Voir
                                </button>

                                {(role === "ADMIN" || role === "AGENT_ARCHIVE") && (
                                  <button
                                    className="btn btn-sm btn-danger"
                                    onClick={() => handleDeleteDocument(doc.id)}
                                  >
                                    Supprimer
                                  </button>
                                )}
                              </div>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  ) : (
                    <div className="alert alert-warning">Aucun document trouvé pour cette archive.</div>
                  )}
                </div>

                <div className="modal-footer">
                  {(role === "ADMIN" || role === "AGENT_ARCHIVE") && (
                    <button
                      className="btn btn-primary"
                      onClick={() => {
                        setShowDocumentsModal(false);
                        openUploadModal(selectedArchive);
                      }}
                    >
                      Upload docs
                    </button>
                  )}

                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={() => {
                      setShowDocumentsModal(false);
                      setSelectedArchive(null);
                      setArchiveDocuments([]);
                    }}
                  >
                    Fermer
                  </button>
                </div>
              </div>
            </div>
          </div>

          <div className="modal-backdrop fade show"></div>
        </>
      )}

      {/* Modal Aperçu document */}
      {showPreviewModal && previewDoc && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog modal-xl">
              <div className="modal-content">
                <div className="modal-header">
                  <h5 className="modal-title">Aperçu - {previewDoc.nomFichier}</h5>
                  <button type="button" className="btn-close" onClick={closePreviewModal}></button>
                </div>

                <div className="modal-body">
                  {previewMode === "text" ? (
                    <pre
                      style={{
                        whiteSpace: "pre-wrap",
                        background: "#f8f9fa",
                        padding: "15px",
                        borderRadius: "8px",
                        maxHeight: "75vh",
                        overflow: "auto",
                      }}
                    >
                      {previewText}
                    </pre>
                  ) : previewUrl ? (
                    previewMode === "image" ? (
                      <img
                        src={previewUrl}
                        alt={previewDoc.nomFichier}
                        style={{
                          maxWidth: "100%",
                          maxHeight: "75vh",
                          objectFit: "contain",
                          display: "block",
                          margin: "0 auto",
                        }}
                      />
                    ) : (
                      <iframe
                        src={previewUrl}
                        title={previewDoc.nomFichier}
                        style={{ width: "100%", height: "75vh", border: "none" }}
                      />
                    )
                  ) : (
                    <div className="alert alert-warning">Aucun aperçu disponible pour ce document.</div>
                  )}
                </div>

                <div className="modal-footer">
                  <button className="btn btn-secondary" onClick={closePreviewModal}>
                    Fermer
                  </button>
                </div>
              </div>
            </div>
          </div>

          <div className="modal-backdrop fade show"></div>
        </>
      )}
    </DashboardLayout>
  );
};

export default ArchivesPage;