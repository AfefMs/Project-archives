import api from "./axiosConfig";

export const getRoles = () => {
  return api.get("/roles");
};

export const createRole = (data) => {
  return api.post("/roles", data);
};

export const deleteRole = (id) => {
  return api.delete(`/roles/${id}`);
};