import React, {createContext,useState} from "react";
import App from "../../App";
const PanNumberContext = createContext();

const PanNumberProvider = ({children})=>{
    const [panNumber, setPanNumber] = useState('');
    return(
        <PanNumberContext.Provider value={{panNumber,setPanNumber}}>
            {children}
            <App />
        </PanNumberContext.Provider>
    );
}
export {PanNumberProvider, PanNumberContext};