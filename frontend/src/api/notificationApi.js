import api from "./axiosConfig";

// ✅ backend retourne Page<NotificationDto>
export const getNotifications = (page = 0, size = 5) => {
  return api.get(`/notifications?page=${page}&size=${size}`);
};

// ✅ utile pour Dashboard/Topbar
export const getNotificationsList = async (page = 0, size = 1000) => {
  const response = await api.get(`/notifications?page=${page}&size=${size}`);
  return response.data?.content || [];
};

export const markNotificationAsRead = (id) => {
  return api.put(`/notifications/${id}/read`);
};

export const deleteNotification = (id) => {
  return api.delete(`/notifications/${id}`);
};