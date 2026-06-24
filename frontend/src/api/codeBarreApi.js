import api from "./axiosConfig";

export const createCodeBarre = (data) => {
  return api.post("/codebarres", data);
};

export const getCodeBarreByValeur = (valeur) => {
  return api.get(`/codebarres/${valeur}`);
};