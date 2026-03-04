import React from 'react';
import ReactDOM from 'react-dom/client';
import './index.css';
import App from './App';
import reportWebVitals from './reportWebVitals';
import { AppProvider } from '../src/Client/context/AppContext';
import { ClientKycProvider } from './Context/ClientKycContext';

import 'bootstrap/dist/css/bootstrap.min.css';
import { UserProvider } from './Context/UserContext';

const root = ReactDOM.createRoot(document.getElementById('root'));

root.render(
//   <React.StrictMode>
// <AppProvider>
//    <App />
// </AppProvider>
//    </React.StrictMode>
<UserProvider>
<ClientKycProvider>
    <App />
  </ClientKycProvider>
  </UserProvider>
);

 //If you want to start measuring performance in your app, pass a function
// to log results (for example: reportWebVitals(console.log))
// or send to an analytics endpoint. Learn more: https://bit.ly/CRA-vitals
// reportWebVitals();


// import React from 'react';
// import ReactDOM from 'react-dom';
// import App from './App';
// import { AppProvider } from './context/AppContext';

// ReactDOM.render(
//   <AppProvider>
//     <App />
//   </AppProvider>,
//   document.getElementById('root')
// );
