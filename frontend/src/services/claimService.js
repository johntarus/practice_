
import axios from 'axios'

export const apiClient = axios.create({
    baseURL: 'http://localhost:8080/api',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json',
    },
})

export const getAllClaims = async () => {
    const response = await apiClient.get('/claims')
    return response.data
}

export const getClaimById = async (id) => {
    const response = await apiClient.get(`/claims/${id}`)
    return response.data
}

export const createClaim = async (claimData, idempotencyKey) => {
    const response = await apiClient.post('/claims', claimData, {
        headers: idempotencyKey ? { 'Idempotency-Key': idempotencyKey } : {},
    })
    return response.data
}

export const updateClaimStatus = async (id, status) => {
    const response = await apiClient.patch(`/claims/${id}/status`, {
        status,
    })
    return response.data
}
