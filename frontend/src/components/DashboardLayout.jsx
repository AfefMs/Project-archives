import Sidebar from "./Sidebar";
import Topbar from "./Topbar";

const DashboardLayout = ({ children }) => {
  return (
    <div
      style={{
        display: "flex",
        minHeight: "100vh",
        backgroundColor: "#f5f7fa",
      }}
    >
      {/* Sidebar */}
      <div
        style={{
          width: "280px",
          backgroundColor: "#2E7D32",
          minHeight: "100vh",
          flexShrink: 0,
        }}
      >
        <Sidebar />
      </div>

      {/* Zone droite */}
      <div
        style={{
          flex: 1,
          display: "flex",
          flexDirection: "column",
          minHeight: "100vh",
        }}
      >
        <Topbar />

        <main
          style={{
            flex: 1,
            padding: "35px",
            backgroundColor: "#f8f9fb",
          }}
        >
          {children}
        </main>
      </div>
    </div>
  );
};

export default DashboardLayout;