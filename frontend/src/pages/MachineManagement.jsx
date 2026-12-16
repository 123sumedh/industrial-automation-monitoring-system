
import { useEffect, useState } from "react";
import {
    Box,
    Button,
    Card,
    CardContent,
    Chip,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle,
    Grid,
    IconButton,
    TextField,
    Typography,
    CircularProgress,
    Alert,
    MenuItem
} from "@mui/material";
import {
    Add,
    Delete,
    Edit,
    PrecisionManufacturing,
} from "@mui/icons-material";

import axios from "axios";

const API_URL = "http://localhost:8080/api/machines";

const emptyMachine = {
    machineCode: "",
    machineName: "",
    machineType: "",
    location: "",
    manufacturer: "",
    modelNumber: "",
    description: "",
    operational: true,
    installationDate: "",
};

function MachineManagement() {
    const [machines, setMachines] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [open, setOpen] = useState(false);
    const [editingId, setEditingId] = useState(null);
    const [machineForm, setMachineForm] = useState(emptyMachine);

    const fetchMachines = async () => {
        try {
            setLoading(true);
            setError("");

            const response = await axios.get(API_URL);
            setMachines(response.data);
        } catch (err) {
            console.error("Error fetching machines:", err);
            setError("Unable to load machines. Check whether the backend is running.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchMachines();
    }, []);

    const handleOpenAdd = () => {
        setEditingId(null);
        setMachineForm(emptyMachine);
        setOpen(true);
    };

    const handleOpenEdit = (machine) => {
        setEditingId(machine.id);

        setMachineForm({
            machineCode: machine.machineCode || "",
            machineName: machine.machineName || "",
            machineType: machine.machineType || "",
            location: machine.location || "",
            manufacturer: machine.manufacturer || "",
            modelNumber: machine.modelNumber || "",
            description: machine.description || "",
            operational: machine.operational ?? true,
            installationDate: machine.installationDate
                ? machine.installationDate.substring(0, 16)
                : "",
        });

        setOpen(true);
    };

    const handleClose = () => {
        setOpen(false);
        setEditingId(null);
        setMachineForm(emptyMachine);
    };

    const handleChange = (event) => {
        const { name, value } = event.target;

        setMachineForm((previous) => ({
            ...previous,
            [name]: value,
        }));
    };

    const handleSubmit = async () => {
        try {
            setError("");

            const payload = {
                ...machineForm,
                installationDate: machineForm.installationDate
                    ? machineForm.installationDate.length === 16
                        ? `${machineForm.installationDate}:00`
                        : machineForm.installationDate
                    : null,
            };

            if (editingId) {
                await axios.put(`${API_URL}/${editingId}`, payload);
            } else {
                await axios.post(API_URL, payload);
            }

            handleClose();
            await fetchMachines();
        } catch (err) {
            console.error("Error saving machine:", err);

            setError(
                err.response?.data?.error ||
                "Unable to save machine. Check the entered details."
            );
        }
    };

    const handleDelete = async (id) => {
        const confirmed = window.confirm(
            "Are you sure you want to delete this machine?"
        );

        if (!confirmed) return;

        try {
            setError("");
            await axios.delete(`${API_URL}/${id}`);
            await fetchMachines();
        } catch (err) {
            console.error("Error deleting machine:", err);
            setError("Unable to delete machine.");
        }
    };

    return (
        <Box sx={{ p: 3, color: "#fff" }}>
            {/* Page Header */}
            <Box
                sx={{
                    display: "flex",
                    justifyContent: "space-between",
                    alignItems: "center",
                    flexWrap: "wrap",
                    gap: 2,
                    mb: 4,
                }}
            >
                <Box>
                    <Typography variant="h4" fontWeight="bold">
                        Machine Management
                    </Typography>

                    <Typography color="grey.400" sx={{ mt: 1 }}>
                        Register, monitor and manage industrial machines.
                    </Typography>
                </Box>

                <Button
                    variant="contained"
                    startIcon={<Add />}
                    onClick={handleOpenAdd}
                >
                    Add Machine
                </Button>
            </Box>

            {error && (
                <Alert severity="error" sx={{ mb: 3 }}>
                    {error}
                </Alert>
            )}

            {/* Machine Summary */}
            <Grid container spacing={2} sx={{ mb: 3 }}>
                <Grid item xs={12} sm={6} md={4}>
                    <Card sx={{ bgcolor: "#1e293b", color: "#fff" }}>
                        <CardContent>
                            <Typography color="grey.400">
                                Total Machines
                            </Typography>

                            <Typography variant="h4" fontWeight="bold">
                                {machines.length}
                            </Typography>
                        </CardContent>
                    </Card>
                </Grid>

                <Grid item xs={12} sm={6} md={4}>
                    <Card sx={{ bgcolor: "#1e293b", color: "#fff" }}>
                        <CardContent>
                            <Typography color="grey.400">
                                Operational
                            </Typography>

                            <Typography variant="h4" fontWeight="bold" color="#4ade80">
                                {machines.filter((m) => m.operational).length}
                            </Typography>
                        </CardContent>
                    </Card>
                </Grid>

                <Grid item xs={12} sm={6} md={4}>
                    <Card sx={{ bgcolor: "#1e293b", color: "#fff" }}>
                        <CardContent>
                            <Typography color="grey.400">
                                Non-operational
                            </Typography>

                            <Typography variant="h4" fontWeight="bold" color="#f87171">
                                {machines.filter((m) => !m.operational).length}
                            </Typography>
                        </CardContent>
                    </Card>
                </Grid>
            </Grid>

            {/* Machine Cards */}
            {loading ? (
                <Box sx={{ display: "flex", justifyContent: "center", p: 5 }}>
                    <CircularProgress />
                </Box>
            ) : machines.length === 0 ? (
                <Typography color="grey.400">
                    No machines registered yet. Click Add Machine to register one.
                </Typography>
            ) : (
                <Grid container spacing={3}>
                    {machines.map((machine) => (
                        <Grid item xs={12} sm={6} lg={4} key={machine.id}>
                            <Card
                                sx={{
                                    bgcolor: "#1e293b",
                                    color: "#fff",
                                    border: "1px solid #334155",
                                    height: "100%",
                                }}
                            >
                                <CardContent>
                                    <Box
                                        sx={{
                                            display: "flex",
                                            justifyContent: "space-between",
                                            alignItems: "center",
                                            mb: 2,
                                        }}
                                    >
                                        <PrecisionManufacturing
                                            sx={{ fontSize: 35, color: "#60a5fa" }}
                                        />

                                        <Chip
                                            label={
                                                machine.operational
                                                    ? "Operational"
                                                    : "Non-operational"
                                            }
                                            color={machine.operational ? "success" : "error"}
                                            size="small"
                                        />
                                    </Box>

                                    <Typography variant="h6" fontWeight="bold">
                                        {machine.machineName}
                                    </Typography>

                                    <Typography color="grey.400" variant="body2">
                                        {machine.machineCode}
                                    </Typography>

                                    <Box sx={{ mt: 2 }}>
                                        <Typography variant="body2" sx={{ mb: 1 }}>
                                            <strong>Type:</strong> {machine.machineType || "N/A"}
                                        </Typography>

                                        <Typography variant="body2" sx={{ mb: 1 }}>
                                            <strong>Location:</strong> {machine.location || "N/A"}
                                        </Typography>

                                        <Typography variant="body2" sx={{ mb: 1 }}>
                                            <strong>Manufacturer:</strong>{" "}
                                            {machine.manufacturer || "N/A"}
                                        </Typography>

                                        <Typography variant="body2">
                                            <strong>Model:</strong> {machine.modelNumber || "N/A"}
                                        </Typography>
                                    </Box>

                                    <Box
                                        sx={{
                                            display: "flex",
                                            justifyContent: "flex-end",
                                            mt: 3,
                                            gap: 1,
                                        }}
                                    >
                                        <IconButton
                                            color="primary"
                                            onClick={() => handleOpenEdit(machine)}
                                            aria-label="Edit machine"
                                        >
                                            <Edit />
                                        </IconButton>

                                        <IconButton
                                            color="error"
                                            onClick={() => handleDelete(machine.id)}
                                            aria-label="Delete machine"
                                        >
                                            <Delete />
                                        </IconButton>
                                    </Box>
                                </CardContent>
                            </Card>
                        </Grid>
                    ))}
                </Grid>
            )}

            {/* Add / Edit Machine Dialog */}
            <Dialog
                open={open}
                onClose={handleClose}
                fullWidth
                maxWidth="sm"
            >
                <DialogTitle>
                    {editingId ? "Update Machine" : "Register New Machine"}
                </DialogTitle>

                <DialogContent>
                    <Grid container spacing={2} sx={{ mt: 0.5 }}>
                        {[
                            { name: "machineCode", label: "Machine Code", required: true },
                            { name: "machineName", label: "Machine Name", required: true },
                            { name: "machineType", label: "Machine Type" },
                            { name: "location", label: "Location" },
                            { name: "manufacturer", label: "Manufacturer" },
                            { name: "modelNumber", label: "Model Number" },
                        ].map((field) => (
                            <Grid item xs={12} sm={6} key={field.name}>
                                <TextField
                                    fullWidth
                                    name={field.name}
                                    label={field.label}
                                    value={machineForm[field.name]}
                                    onChange={handleChange}
                                    required={field.required || false}
                                    disabled={editingId !== null && field.name === "machineCode"}
                                />
                            </Grid>
                        ))}

                        <Grid item xs={12}>
                            <TextField
                                fullWidth
                                multiline
                                rows={3}
                                name="description"
                                label="Description"
                                value={machineForm.description}
                                onChange={handleChange}
                            />
                        </Grid>

                        <Grid item xs={12}>
                            <TextField
                                fullWidth
                                type="datetime-local"
                                name="installationDate"
                                label="Installation Date"
                                InputLabelProps={{ shrink: true }}
                                value={machineForm.installationDate}
                                onChange={handleChange}
                            />
                        </Grid>

                        <Grid item xs={12}>
                            <TextField
                                select
                                fullWidth
                                name="operational"
                                label="Machine Status"
                                value={machineForm.operational ? "true" : "false"}
                                onChange={(event) =>
                                    setMachineForm((previous) => ({
                                        ...previous,
                                        operational: event.target.value === "true",
                                    }))
                                }
                            >
                                <MenuItem value="true">
                                    Operational
                                </MenuItem>

                                <MenuItem value="false">
                                    Non-operational
                                </MenuItem>
                            </TextField>
                        </Grid>
                    </Grid>
                </DialogContent>

                <DialogActions sx={{ p: 2 }}>
                    <Button onClick={handleClose} color="inherit">
                        Cancel
                    </Button>

                    <Button
                        variant="contained"
                        onClick={handleSubmit}
                        disabled={
                            !machineForm.machineCode.trim() ||
                            !machineForm.machineName.trim()
                        }
                    >
                        {editingId ? "Update Machine" : "Register Machine"}
                    </Button>
                </DialogActions>
            </Dialog>
        </Box>
    );
}

export default MachineManagement;
