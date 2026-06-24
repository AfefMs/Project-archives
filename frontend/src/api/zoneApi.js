import api from "./axiosConfig";

export const getZones = () => {
  return api.get("/zones");
};

export const createZone = (data) => {
  return api.post("/zones", data);
};