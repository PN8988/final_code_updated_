// ClientKycContext.js
import React, { createContext, useContext, useState, useEffect } from "react";

const ClientKycContext = createContext();

export const ClientKycProvider = ({ children }) => {
  const [client, setClient] = useState({
    userId: null,
    fullName:"",
    panNumber: "",
    profileStatus: "INCOMPLETE",
  });

  const setPanNumber = (panNumber) => {
    setClient(prev => ({
      ...prev,
      panNumber,
      profileStatus: "BASIC_KYC_DONE",
    }));
  };

  useEffect(() => {
  console.log("🧠 ClientKyc state:", client);
}, [client]);

  return (
    <ClientKycContext.Provider value={{ client, setClient, setPanNumber }}>
      {children}
    </ClientKycContext.Provider>
  );
};

export const useClientKyc = () => {
  const ctx = useContext(ClientKycContext);
  if (!ctx) {
    throw new Error("useClientKyc must be used inside ClientKycProvider");
  }
  return ctx;
};
