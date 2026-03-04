import axios from "axios";

const API_URL = "http://localhost:8080/api/bank";

// ----------------------------
// BANK ACCOUNT APIs
// ----------------------------

export const getAllBankAccounts = () =>
  axios.get(`${API_URL}/getAll`);

export const getBanksByPan = (pan) =>
  axios.get(`${API_URL}/getByPan/${pan}`);

export const saveBankAccount = (data) =>
  axios.post(`${API_URL}/saveBank`, data);

export const updateBankAccount = (id, data) =>
  axios.put(`${API_URL}/update/${id}`, data);

export const deleteBankAccount = (id) =>
  axios.delete(`${API_URL}/delete/${id}`);


// ✅ Corrected — addBankAccount must include profileId in URL
export const addBankAccount = (profileId, data) =>
  axios.post(`${API_URL}/addBankAccounts/${profileId}`, data);



const API_BASE = "http://localhost:8080/api/bank";

// export const getBankMasterList = () => axios.get(`${API_BASE}/getbankDetailsMaster`);
// export const getBankByIfsc = (ifsc) =>
//   axios.get(`http://localhost:8080/api/bank/ifsc/${ifsc}`);



export const getBankMasterList = (ifscCode) =>
  axios.get(`http://localhost:8080/api/bank-master/${ifscCode}`);

export const getBankByIfsc = (ifscCode) =>
  axios.get(`http://localhost:8080/api/bank/${ifscCode}`);
// ----------------------------
// BANK MASTER APIs
// ----------------------------

// export const getBankMasterList = () =>
//   axios.get(`${API_URL}/getbankDetailsMaster`);

// export const getBankByIfsc = (ifsc) =>
//   axios.get(`${API_URL}/getBankByIfsc/${ifsc}`);

export const deleteBankMaster = (ifsc) =>
  axios.delete(`${API_URL}/deleteBankMaster/${ifsc}`);

export const saveBankMaster = (data) =>
  axios.post(`${API_URL}/bankDetailsMaster`, data);
