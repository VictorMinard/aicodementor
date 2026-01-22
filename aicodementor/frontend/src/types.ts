export interface Exercise {
    id: number;
    title: string;
    difficulty: string;
    state: boolean;
    description: string;
    template: string;
    concepts: string;
    solution?: string;
    uniTests?: string;
    teacherID?: number;
}

export interface Student {
    id: number;
    lastName: string;
    firstName: string;
    adress: string;
}

export interface Teacher {
    id: number;
    lastName: string;
    firstName: string;
}

export interface Submission {
    id: number;
    exerciseID: number;
    studentID: number;
    finished: boolean;
    solutionSend: string | null;
}

export type ExerciseStatus = 'not-started' | 'in-progress' | 'finished';

export interface ExerciseWithStatus extends Exercise {
    status: ExerciseStatus;
    submissionId: number | null;
}

