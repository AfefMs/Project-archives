import api from "./axiosConfig";

export const getMouvements = (page = 0, size = 5) => {
  return api.get(`/mouvements?page=${page}&size=${size}`);
};

export const getMouvementsList = async (page = 0, size = 1000) => {
  const response = await api.get(`/mouvements?page=${page}&size=${size}`);
  return response.data.content || [];
};

export const createMouvement = (data) => {
  return api.post("/mouvements", data);
};