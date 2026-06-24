import api from "./axiosConfig";

export const getEmplacements = () => {
  return api.get("/emplacements");
};

export const createEmplacement = (data) => {
  return api.post("/emplacements", data);
};

export const deleteEmplacement = (id) => {
  return api.delete(`/emplacements/${id}`);
};