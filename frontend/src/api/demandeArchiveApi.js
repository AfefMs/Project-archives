import api from "./axiosConfig";

// Page (backend retourne Page<DemandeArchiveDto>)
export const getDemandes = (page = 0, size = 5) => {
  return api.get(`/demandes?page=${page}&size=${size}`);
};

// ✅ LISTE (utile pour DashboardPage)
export const getDemandesList = async (page = 0, size = 1000) => {
  const response = await getDemandes(page, size);
  return response.data?.content || [];
};

// ✅ compatible:
// - createDemande({ archiveId: 5 })
// - createDemande(5)
export const createDemande = (dataOrArchiveId) => {
  if (typeof dataOrArchiveId === "number" || typeof dataOrArchiveId === "string") {
    return api.post("/demandes", { archiveId: Number(dataOrArchiveId) });
  }
  return api.post("/demandes", dataOrArchiveId);
};

export const validerDemande = (id) => {
  return api.put(`/demandes/${id}/valider`);
};

export const refuserDemande = (id) => {
  return api.put(`/demandes/${id}/refuser`);
};

export const deleteDemande = (id) => {
  return api.delete(`/demandes/${id}`);
};