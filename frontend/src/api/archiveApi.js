import api from "./axiosConfig";

/**
 * Récupérer les archives (pagination Spring)
 */
export const getArchives = (page = 0, size = 5) => {
  return api.get(`/archives?page=${page}&size=${size}`);
};

/**
 * Récupérer toutes les archives (utilisé pour filtres frontend)
 */
export const getArchivesList = async (page = 0, size = 1000) => {
  const response = await api.get(`/archives?page=${page}&size=${size}`);
  return response.data.content || [];
};

/**
 * Créer une archive
 */
export const createArchive = (data) => {
  return api.post("/archives", data);
};

/**
 * Supprimer une archive
 */
export const deleteArchive = (id) => {
  return api.delete(`/archives/${id}`);
};

/**
 * Retourner une archive
 */
export const retournerArchive = (id) => {
  return api.put(`/archives/${id}/retour`);
};