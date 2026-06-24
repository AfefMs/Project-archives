import api from "./axiosConfig";

export const getUtilisateurs = (page = 0, size = 5) => {
  return api.get(`/utilisateurs?page=${page}&size=${size}`);
};

export const getUtilisateursList = async (page = 0, size = 1000) => {
  const response = await api.get(`/utilisateurs?page=${page}&size=${size}`);
  return response.data.content || [];
};

export const createUtilisateur = (data) => {
  return api.post("/utilisateurs", data);
};

export const updateUtilisateur = (id, data) => {
  return api.put(`/utilisateurs/${id}`, data);
};