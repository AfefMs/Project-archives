import api from "./axiosConfig";

/**
 * Upload d'un seul document
 */
export const uploadDocument = (archiveId, file) => {
  const formData = new FormData();
  formData.append("file", file);

  return api.post(`/documents/upload/${archiveId}`, formData, {
    headers: {
      "Content-Type": "multipart/form-data",
    },
  });
};

/**
 * Upload de plusieurs documents
 */
export const uploadMultipleDocuments = (archiveId, files) => {
  const formData = new FormData();

  for (let i = 0; i < files.length; i++) {
    formData.append("files", files[i]);
  }

  return api.post(`/documents/upload-multiple/${archiveId}`, formData, {
    headers: {
      "Content-Type": "multipart/form-data",
    },
  });
};

/**
 * Récupérer tous les documents d'une archive
 */
export const getDocumentsByArchive = (archiveId) => {
  return api.get(`/documents/archive/${archiveId}`);
};

/**
 * Supprimer un document
 */
export const deleteDocument = (documentId) => {
  return api.delete(`/documents/${documentId}`);
};

/**
 * Télécharger / prévisualiser un document
 * -> responseType blob obligatoire pour afficher PDF, image, texte, etc.
 */
export const downloadDocument = (documentId) => {
  return api.get(`/documents/download/${documentId}`, {
    responseType: "blob",
  });
};