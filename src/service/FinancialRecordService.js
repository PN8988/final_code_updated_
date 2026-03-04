import axios from "axios";

const BASE_URL = "http://localhost:8080/api/financial";

export const addFinancialRecord = (data) =>
  axios.post(`${BASE_URL}/add/${data.clientProfileId}`, data);

export const getFinancialRecords = (clientId) =>
  axios.get(`${BASE_URL}/list/${clientId}`);

export const updateFinancialRecord = (recordId, data) =>
  axios.put(`${BASE_URL}/update/${recordId}`, data);


