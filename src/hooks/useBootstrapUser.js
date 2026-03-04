import axios from "axios";

const API = "http://localhost:8080/api";

export const bootstrapUser = async (userId) => {

  // 1️⃣ Ensure client exists
  let client;

  try {
    const res = await axios.get(`${API}/clients/by-user/${userId}`);
    client = res.data;
  } catch (err) {
    if (err.response?.status === 404) {
      const res = await axios.post(`${API}/clients`, { userId });
      client = res.data;
    } else {
      throw err;
    }
  }

  // 2️⃣ Ensure profile exists
  let profile;

  try {
    const res = await axios.get(`${API}/client-profiles/by-user/${userId}`);
    profile = res.data;
  } catch (err) {
    if (err.response?.status === 404) {
      const res = await axios.post(`${API}/client-profiles`, { userId });
      profile = res.data;
    } else {
      throw err;
    }
  }

  return {
    client,
    profile
  };
};