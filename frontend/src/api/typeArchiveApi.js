import api from "./axiosConfig";

export const getTypesArchives = () => {
  return api.get("/types");
};

export const createTypeArchive = (data) => {
  return api.post("/types", data);
};

export const updateTypeArchive = (id, data) => {
  return api.put(`/types/${id}`, data);
};